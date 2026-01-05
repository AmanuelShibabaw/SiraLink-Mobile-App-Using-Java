package com.siralink.app.data.repository;

import androidx.lifecycle.MutableLiveData;

import com.siralink.app.data.models.ApplyRequest;
import com.siralink.app.data.remote.ApiInterface;
import com.siralink.app.data.remote.RetrofitClient;
import com.siralink.app.utils.NetworkResult;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApplicationRepository {

    private static ApplicationRepository instance;
    private final ApiInterface api;

    private ApplicationRepository() {
        api = RetrofitClient.getInstance().create(ApiInterface.class);
    }

    public static synchronized ApplicationRepository getInstance() {
        if (instance == null) {
            instance = new ApplicationRepository();
        }
        return instance;
    }

    public void applyForJob(
            String token,
            ApplyRequest request,
            MutableLiveData<NetworkResult<Void>> liveData
    ) {
        liveData.postValue(NetworkResult.loading());

        api.applyForJob("Bearer " + token, request)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            liveData.postValue(NetworkResult.success(null));
                        } else {
                            liveData.postValue(
                                    NetworkResult.error(
                                            "Application failed (" + response.code() + ")",
                                            null
                                    )
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        liveData.postValue(
                                NetworkResult.error("Network error: " + t.getMessage(), null)
                        );
                    }
                });
    }
}
