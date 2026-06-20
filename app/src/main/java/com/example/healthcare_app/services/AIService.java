package com.example.healthcare_app.services;

import android.os.Handler;
import android.os.Looper;

import com.example.healthcare_app.BuildConfig;
import com.example.healthcare_app.utils.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIService {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public AIService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .build();
    }

    public void estimateCaloriesFromMealText(String mealsText, CalorieCallback callback) {
        if (mealsText == null || mealsText.trim().isEmpty()) {
            postCalorie(callback, CalorieEstimate.failure("Vui lòng nhập mô tả bữa ăn"));
            return;
        }

        String prompt = "Bạn là trợ lý ước tính calo cho app quản lý sức khỏe cá nhân. "
                + "Chỉ trả về JSON hợp lệ, không markdown. "
                + "Đọc mô tả bữa ăn tiếng Việt sau và ước tính calo tham khảo. "
                + "Không chẩn đoán bệnh, không kê đơn thuốc.\n"
                + "Mô tả bữa ăn: " + mealsText + "\n"
                + "Schema JSON bắt buộc: {"
                + "\"total_calories\": 1800,"
                + "\"items\": [{\"meal\":\"sáng\",\"description\":\"bún bò tô vừa\",\"estimated_calories\":600}],"
                + "\"note\":\"Đây chỉ là ước tính tham khảo.\""
                + "}";

        callGemini(prompt, new RawAiCallback() {
            @Override
            public void onSuccess(String text) {
                postCalorie(callback, parseCalorieEstimate(text));
            }

            @Override
            public void onError(String message) {
                postCalorie(callback, CalorieEstimate.failure(message));
            }
        });
    }

    public void generateHealthInsight(HealthInsightInput input, InsightCallback callback) {
        String prompt = "Bạn là trợ lý lối sống trong app HealthCare Mini. "
                + "Hãy phân tích dữ liệu sức khỏe trong ngày bằng tiếng Việt, ngắn gọn, dễ hiểu. "
                + "Chỉ trả về JSON hợp lệ, không markdown. "
                + "Tuyệt đối không chẩn đoán bệnh, không kê đơn thuốc, không nói chắc chắn người dùng mắc bệnh. "
                + "Nếu BMI quá thấp hoặc quá cao, chỉ nhắc theo dõi thêm hoặc hỏi chuyên gia y tế.\n"
                + "Dữ liệu hôm nay:\n"
                + String.format(Locale.getDefault(), "Chiều cao: %.1f cm\n", input.heightCm)
                + String.format(Locale.getDefault(), "Cân nặng: %.1f kg\n", input.weightKg)
                + String.format(Locale.getDefault(), "BMI: %.1f\n", input.bmi)
                + "Nước đã uống: " + input.waterMl + " ml\n"
                + "Mục tiêu nước: " + input.targetWaterMl + " ml\n"
                + String.format(Locale.getDefault(), "Giấc ngủ: %.1f giờ\n", input.sleepHours)
                + "Mô tả bữa ăn: " + safe(input.mealsText) + "\n"
                + "Tổng calo ước tính: " + input.totalCalories + " kcal\n"
                + "Mục tiêu calo: " + input.targetCalories + " kcal\n"
                + "Ghi chú sức khỏe: " + safe(input.note) + "\n"
                + "Schema JSON bắt buộc: {"
                + "\"summary\":\"...\","
                + "\"calorie_comment\":\"...\","
                + "\"water_comment\":\"...\","
                + "\"sleep_comment\":\"...\","
                + "\"advice\":[\"...\",\"...\",\"...\"],"
                + "\"safety_note\":\"Thông tin chỉ mang tính tham khảo, không thay thế tư vấn y tế.\""
                + "}";

        callGemini(prompt, new RawAiCallback() {
            @Override
            public void onSuccess(String text) {
                postInsight(callback, parseHealthInsight(text));
            }

            @Override
            public void onError(String message) {
                postInsight(callback, HealthInsight.failure(message));
            }
        });
    }

    private void callGemini(String prompt, RawAiCallback callback) {
        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError("Chưa cấu hình GEMINI_API_KEY trong local.properties");
            return;
        }

        try {
            JSONObject body = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);
            parts.put(textPart);
            content.put("parts", parts);
            contents.put(content);
            body.put("contents", contents);

            JSONObject generationConfig = new JSONObject();
            generationConfig.put("temperature", 0.2);
            generationConfig.put("responseMimeType", "application/json");
            body.put("generationConfig", generationConfig);

            String url = Constants.GEMINI_ENDPOINT + "?key=" + apiKey;
            Request request = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Không thể kết nối AI lúc này, vui lòng thử lại sau");
                }

                @Override
                public void onResponse(Call call, Response response) {
                    try {
                        String responseBody = response.body() == null ? "" : response.body().string();
                        if (!response.isSuccessful()) {
                            callback.onError("AI API lỗi hoặc hết quota, vui lòng thử lại sau");
                            return;
                        }
                        String text = extractGeminiText(responseBody);
                        if (text.trim().isEmpty()) {
                            callback.onError("AI chưa trả về dữ liệu rõ ràng");
                            return;
                        }
                        callback.onSuccess(text);
                    } catch (Exception e) {
                        callback.onError("Không đọc được phản hồi từ AI");
                    } finally {
                        response.close();
                    }
                }
            });
        } catch (JSONException e) {
            callback.onError("Không tạo được yêu cầu AI");
        }
    }

    private String extractGeminiText(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return "";
        }
        JSONObject content = candidates.optJSONObject(0).optJSONObject("content");
        if (content == null) {
            return "";
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return "";
        }
        return parts.optJSONObject(0).optString("text", "");
    }

    private CalorieEstimate parseCalorieEstimate(String aiText) {
        try {
            String jsonText = extractJsonObject(aiText);
            JSONObject json = new JSONObject(jsonText);
            int totalCalories = json.optInt("total_calories", 0);
            return new CalorieEstimate(true, totalCalories, json.toString(), json.optString("note", ""), null);
        } catch (Exception e) {
            return CalorieEstimate.failure("AI trả về dữ liệu calo chưa đúng định dạng");
        }
    }

    private HealthInsight parseHealthInsight(String aiText) {
        try {
            String jsonText = extractJsonObject(aiText);
            JSONObject json = new JSONObject(jsonText);
            return new HealthInsight(true, json.toString(), null);
        } catch (Exception e) {
            return HealthInsight.failure("AI trả về lời khuyên chưa đúng định dạng");
        }
    }

    private String extractJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Không có" : value;
    }

    private void postCalorie(CalorieCallback callback, CalorieEstimate result) {
        mainHandler.post(() -> callback.onResult(result));
    }

    private void postInsight(InsightCallback callback, HealthInsight result) {
        mainHandler.post(() -> callback.onResult(result));
    }

    public interface CalorieCallback {
        void onResult(CalorieEstimate result);
    }

    public interface InsightCallback {
        void onResult(HealthInsight result);
    }

    private interface RawAiCallback {
        void onSuccess(String text);

        void onError(String message);
    }

    public static class CalorieEstimate {
        public final boolean success;
        public final int totalCalories;
        public final String rawJson;
        public final String note;
        public final String errorMessage;

        public CalorieEstimate(boolean success, int totalCalories, String rawJson, String note, String errorMessage) {
            this.success = success;
            this.totalCalories = totalCalories;
            this.rawJson = rawJson;
            this.note = note;
            this.errorMessage = errorMessage;
        }

        public static CalorieEstimate failure(String message) {
            return new CalorieEstimate(false, 0, "", "", message);
        }
    }

    public static class HealthInsight {
        public final boolean success;
        public final String rawJson;
        public final String errorMessage;

        public HealthInsight(boolean success, String rawJson, String errorMessage) {
            this.success = success;
            this.rawJson = rawJson;
            this.errorMessage = errorMessage;
        }

        public static HealthInsight failure(String message) {
            return new HealthInsight(false, "", message);
        }
    }

    public static class HealthInsightInput {
        public double heightCm;
        public double weightKg;
        public double bmi;
        public int waterMl;
        public int targetWaterMl;
        public double sleepHours;
        public String mealsText;
        public int totalCalories;
        public int targetCalories;
        public String note;
    }
}
