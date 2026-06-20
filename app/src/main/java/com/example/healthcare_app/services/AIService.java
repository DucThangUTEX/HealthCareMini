package com.example.healthcare_app.services;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.healthcare_app.BuildConfig;
import com.example.healthcare_app.utils.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;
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
    private static final String TAG = "GEMINI_API";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static volatile long nextAllowedRequestTimeMs = 0;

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
        String prompt = "Bạn là trợ lý lối sống cho HealthCare Mini. "
                + "Phân tích ngắn gọn bằng tiếng Việt. Chỉ trả JSON hợp lệ, không markdown. "
                + "Không chẩn đoán bệnh, không kê đơn thuốc.\n"
                + "Dữ liệu: "
                + String.format(Locale.getDefault(), "cân nặng %.1fkg, chiều cao %.1fcm, BMI %.1f, ",
                input.weightKg, input.heightCm, input.bmi)
                + "nước " + input.waterMl + "/" + input.targetWaterMl + "ml, "
                + String.format(Locale.getDefault(), "ngủ %.1fh, ", input.sleepHours)
                + "calo " + input.totalCalories + "/" + input.targetCalories + "kcal, "
                + "bữa ăn: " + safe(input.mealsText) + ".\n"
                + "JSON bắt buộc: {"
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
        String apiKey = BuildConfig.GEMINI_API_KEY == null ? "" : BuildConfig.GEMINI_API_KEY.trim();
        if (apiKey.isEmpty()) {
            callback.onError("Chưa cấu hình GEMINI_API_KEY trong local.properties");
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextAllowedRequestTimeMs) {
            long waitSeconds = Math.max(1, (nextAllowedRequestTimeMs - now + 999) / 1000);
            callback.onError("Gemini đang bị giới hạn tạm thời. Vui lòng thử lại sau " + waitSeconds + " giây.");
            return;
        }

        Log.d(TAG, "API key length = " + apiKey.length());
        callGeminiWithModel(prompt, 0, callback);
    }

    private void callGeminiWithModel(String prompt, int modelIndex, RawAiCallback callback) {
        if (modelIndex >= Constants.GEMINI_FALLBACK_MODELS.length) {
            callback.onError("AI API lỗi: tất cả model Gemini đều không khả dụng. Xem Logcat GEMINI_API để biết chi tiết.");
            return;
        }

        String apiKey = BuildConfig.GEMINI_API_KEY == null ? "" : BuildConfig.GEMINI_API_KEY.trim();
        if (apiKey.isEmpty()) {
            callback.onError("Chưa cấu hình GEMINI_API_KEY trong local.properties");
            return;
        }

        String model = Constants.GEMINI_FALLBACK_MODELS[modelIndex];
        String endpoint = Constants.getGeminiEndpoint(model);
        Log.d(TAG, "Calling Gemini model: " + model);
        Log.d(TAG, "Gemini endpoint: " + endpoint);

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
            generationConfig.put("maxOutputTokens", 512);
            body.put("generationConfig", generationConfig);

            Request request = new Request.Builder()
                    .url(endpoint)
                    .addHeader("x-goog-api-key", apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Connection error when calling Gemini", e);
                    callback.onError("Không thể kết nối AI lúc này, vui lòng thử lại sau");
                }

                @Override
                public void onResponse(Call call, Response response) {
                    boolean shouldRetryFallback = false;
                    String errorMessage = null;
                    String successText = null;

                    try {
                        String responseBody = response.body() == null ? "" : response.body().string();
                        if (!response.isSuccessful()) {
                            int code = response.code();
                            Log.e(TAG, "Gemini model failed: " + model + " | HTTP " + code + " | Body: " + responseBody);
                            if (code == 429) {
                                int retrySeconds = parseRetryDelaySeconds(responseBody);
                                nextAllowedRequestTimeMs = System.currentTimeMillis() + retrySeconds * 1000L;
                                Log.e(TAG, "Gemini 429 cooldown set to " + retrySeconds + " seconds");
                            }
                            shouldRetryFallback = shouldRetryWithFallback(code, modelIndex);
                            errorMessage = buildHttpErrorMessage(code);
                        } else if (responseBody.trim().isEmpty()) {
                            errorMessage = "AI chưa trả về dữ liệu rõ ràng";
                        } else {
                            String text = extractGeminiText(responseBody);
                            if (text.trim().isEmpty()) {
                                errorMessage = "AI chưa trả về dữ liệu rõ ràng";
                            } else {
                                successText = text;
                            }
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Invalid JSON response from Gemini", e);
                        errorMessage = "Không đọc được phản hồi từ AI";
                    } catch (Exception e) {
                        Log.e(TAG, "Unexpected error when reading Gemini response", e);
                        errorMessage = "Không đọc được phản hồi từ AI";
                    } finally {
                        response.close();
                    }

                    if (shouldRetryFallback) {
                        String nextModel = Constants.GEMINI_FALLBACK_MODELS[modelIndex + 1];
                        Log.d(TAG, "Retrying Gemini with fallback model: " + nextModel);
                        callGeminiWithModel(prompt, modelIndex + 1, callback);
                    } else if (successText != null) {
                        callback.onSuccess(successText);
                    } else {
                        callback.onError(errorMessage == null ? "Không đọc được phản hồi từ AI" : errorMessage);
                    }
                }
            });
        } catch (JSONException e) {
            callback.onError("Không tạo được yêu cầu AI");
        }
    }

    private boolean shouldRetryWithFallback(int code, int modelIndex) {
        return (code == 429 || code == 404) && modelIndex + 1 < Constants.GEMINI_FALLBACK_MODELS.length;
    }

    private String buildHttpErrorMessage(int code) {
        switch (code) {
            case 400:
                return "AI API lỗi HTTP 400: request/model chưa hợp lệ. Xem Logcat GEMINI_API để biết chi tiết.";
            case 403:
                return "AI API lỗi HTTP 403: API key không hợp lệ hoặc chưa có quyền dùng Gemini.";
            case 404:
                return "AI API lỗi HTTP 404: model hoặc endpoint không tồn tại.";
            case 429:
                return "AI API lỗi HTTP 429: vượt quota hoặc rate limit.";
            default:
                return "AI API lỗi HTTP " + code + ". Xem Logcat GEMINI_API để biết chi tiết.";
        }
    }

    private int parseRetryDelaySeconds(String responseBody) {
        try {
            Integer retrySeconds = findRetryDelaySeconds(new JSONObject(responseBody));
            return retrySeconds == null || retrySeconds <= 0 ? 60 : retrySeconds;
        } catch (Exception e) {
            return 60;
        }
    }

    private Integer findRetryDelaySeconds(Object value) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            String retryDelay = object.optString("retryDelay", "");
            if (!retryDelay.isEmpty()) {
                return parseRetryDelayValue(retryDelay);
            }

            Iterator<String> keys = object.keys();
            while (keys.hasNext()) {
                Object child = object.opt(keys.next());
                if (child == null || child == JSONObject.NULL) {
                    continue;
                }
                Integer result = findRetryDelaySeconds(child);
                if (result != null) {
                    return result;
                }
            }
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = 0; i < array.length(); i++) {
                Object child = array.opt(i);
                if (child == null || child == JSONObject.NULL) {
                    continue;
                }
                Integer result = findRetryDelaySeconds(child);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private int parseRetryDelayValue(String retryDelay) {
        try {
            String normalized = retryDelay.trim().toLowerCase(Locale.US);
            if (normalized.endsWith("s")) {
                normalized = normalized.substring(0, normalized.length() - 1);
            }
            return Math.max(1, (int) Math.ceil(Double.parseDouble(normalized)));
        } catch (NumberFormatException e) {
            return 60;
        }
    }

    private String extractGeminiText(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return "";
        }
        JSONObject candidate = candidates.optJSONObject(0);
        if (candidate == null) {
            return "";
        }
        JSONObject content = candidate.optJSONObject("content");
        if (content == null) {
            return "";
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return "";
        }
        JSONObject part = parts.optJSONObject(0);
        return part == null ? "" : part.optString("text", "");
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
