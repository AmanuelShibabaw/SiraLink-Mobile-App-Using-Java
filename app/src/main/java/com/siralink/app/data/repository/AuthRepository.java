package com.siralink.app.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import com.siralink.app.data.models.AuthResponse;
import com.siralink.app.data.models.User;
import com.siralink.app.data.remote.ApiInterface;
import com.siralink.app.data.remote.RetrofitClient;
import com.siralink.app.utils.NetworkResult;
import com.siralink.app.utils.SharedPrefManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private static AuthRepository instance;
    private final ApiInterface api;

    private AuthRepository() {
        api = RetrofitClient.getInstance().create(ApiInterface.class);
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public void login(String email, String password, MutableLiveData<NetworkResult<User>> liveData, Context context) {
        liveData.postValue(NetworkResult.loading());

        // Create Map for JSON Body
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", email);
        credentials.put("password", password);

        Log.d("API_LOGIN", "Attempting login with email: " + email);

        api.login(credentials).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {

                // Log HTTP response code and raw response
                Log.d("API_LOGIN", "HTTP Code: " + response.code());
                Log.d("API_LOGIN", "Raw response: " + response.raw());

                if (response.body() != null) {
                    AuthResponse authResponse = response.body();
                    Log.d("API_LOGIN", "Success: " + authResponse.isSuccess());
                    Log.d("API_LOGIN", "Message: " + authResponse.getMessage());
                    Log.d("API_LOGIN", "Token: " + authResponse.getToken());
                    if (authResponse.getUser() != null) {
                        Log.d("API_LOGIN", "User ID: " + authResponse.getUser().getId());
                        Log.d("API_LOGIN", "User Email: " + authResponse.getUser().getEmail());
                    }
                } else {
                    Log.e("API_LOGIN", "Response body is NULL");
                }

                try {
                    // Call your usual handler
                    handleResponse(response, liveData, context, true);
                } catch (Exception e) {
                    // Catch any crash in response handling and log it
                    Log.e("API_LOGIN", "Exception in handleResponse", e);
                    liveData.postValue(NetworkResult.error("Exception: " + e.getMessage(), null));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Log.e("API_LOGIN", "Network failure", t);
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    public void register(String email, String password, String role, MutableLiveData<NetworkResult<User>> liveData, Context context) {
        liveData.postValue(NetworkResult.loading());

        // Create Map for JSON Body
        Map<String, String> details = new HashMap<>();
        details.put("email", email);
        details.put("password", password);
        details.put("role", role);

        api.register(details).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                Log.d("API", "Code: " + response.code());
                Log.d("API", "Raw: " + response.raw());

                if (response.body() != null) {
                    Log.d("API", "Message: " + response.body().getMessage());
                } else {
                    Log.e("API", "Body is null");
                }

                handleResponse(response, liveData, context, false);
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    /**
     * Helper method to process both Login and Register responses consistently
     */
    private void handleResponse(
            Response<AuthResponse> response,
            MutableLiveData<NetworkResult<User>> liveData,
            Context context,
            boolean isLogin
    ) {
        AuthResponse authBody = response.body();

        if (response.isSuccessful() && authBody != null) {

            if (isLogin) {
                // LOGIN FLOW
                String token = authBody.getToken();
                User user = authBody.getUser();

                if (token != null && user != null) {
                    SharedPrefManager spm = SharedPrefManager.getInstance(context);
                    spm.saveAuthToken(token);
                    spm.saveUserRole(user.getRole());
                    spm.saveUserId(user.getId());

                    liveData.postValue(NetworkResult.success(user));
                } else {
                    liveData.postValue(NetworkResult.error("Invalid server response", null));
                }

            } else {
                // REGISTER FLOW
                // No token expected, just success message
                liveData.postValue(NetworkResult.success(null));
            }

        } else {
            // ERROR BODY
            String msg = "Request failed (Error " + response.code() + ")";
            try {
                if (response.errorBody() != null) {
                    String err = response.errorBody().string();
                    org.json.JSONObject obj = new org.json.JSONObject(err);
                    if (obj.has("message")) msg = obj.getString("message");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            liveData.postValue(NetworkResult.error(msg, null));
        }
    }


}