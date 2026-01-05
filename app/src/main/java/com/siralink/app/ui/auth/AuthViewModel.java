package com.siralink.app.ui.auth;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.siralink.app.data.models.User;
import com.siralink.app.data.repository.AuthRepository;
import com.siralink.app.utils.NetworkResult;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository repository = AuthRepository.getInstance();
    private final MutableLiveData<NetworkResult<User>> loginResult = new MutableLiveData<>();
    private final MutableLiveData<NetworkResult<User>> registerResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application app) { super(app); }

    public LiveData<NetworkResult<User>> getLoginResult() { return loginResult; }
    public LiveData<NetworkResult<User>> getRegisterResult() { return registerResult; }

    public void login(String e, String p) {
        repository.login(e, p, loginResult, getApplication().getApplicationContext());
    }

    public void register(String e, String p, String r) {
        repository.register(e, p, r, registerResult, getApplication().getApplicationContext());
    }
}