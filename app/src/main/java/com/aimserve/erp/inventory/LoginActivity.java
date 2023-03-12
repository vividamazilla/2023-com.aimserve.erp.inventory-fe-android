package com.aimserve.erp.inventory;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.UserToken;

import java.util.List;

public class LoginActivity extends AppCompatActivity {
    FrameLayout progressLayout;
    EditText username, password;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        progressLayout = findViewById(R.id.progressLayoutLogin);
        username = findViewById(R.id.editTextTextPersonName);
        password = findViewById(R.id.editTextTextPassword);
        Button reset = this.findViewById(R.id.buttonReset);
        reset.setOnClickListener(view -> {
            username.setText("");
            password.setText("");
        });
        Button login = this.findViewById(R.id.buttonLogin);
        login.setOnClickListener(view -> {
            if (username.getText().length() != 0 && password.getText().length() != 0) {
                APIManagerImpl api = new APIManagerImpl(this, AppConstants.APP_SERVER_URL, AppConstants.APP_DEBUG);
                api.postLogin(username.getText().toString(), password.getText().toString(), new APIManagerInterface.GetDataLsn() {
                    @Override
                    public void onStart() {
                        progressLayout.setVisibility(View.VISIBLE);
                    }
                    @Override
                    public void onSuccess(UserToken token) {
                        progressLayout.setVisibility(View.GONE);
                        SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.APP_SHAREDPREF, MODE_PRIVATE);
                        SharedPreferences.Editor edit = sharedPreferences.edit();
                        edit.putInt(AppConstants.APP_SHAREDPREF_USERID, token.getUserid());
                        edit.putString(AppConstants.APP_SHAREDPREF_USERNM, token.getUsername());
                        edit.putString(AppConstants.APP_SHAREDPREF_USERAT, token.getRequesttoken());
                        edit.commit();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        LoginActivity.this.finish();
                    }
                    @Override
                    public void onFailure(int statusCode, String msg) {
                        progressLayout.setVisibility(View.GONE);
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG);
                    }
                });
            }
        });
    }
}