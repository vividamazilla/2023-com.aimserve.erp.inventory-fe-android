package com.aimserve.erp.inventory;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.User2Token;

public class LoginActivity extends AppCompatActivity {
    FrameLayout progressLayout;
    EditText username, password, server;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.APP_SHAREDPREF, MODE_PRIVATE);
        progressLayout = findViewById(R.id.progressLayoutLogin);
        username = findViewById(R.id.editTextTextPersonName);
        password = findViewById(R.id.editTextTextPassword);
        server = findViewById(R.id.editTextTextServer);
        server.setHint(AppConstants.APP_SERVER_URL);
        if (!sharedPreferences.getString(AppConstants.APP_SHAREDPREF_SERVER_URL, "").equals("")) {
            server.setText(sharedPreferences.getString(AppConstants.APP_SHAREDPREF_SERVER_URL, ""));
        }
        server.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void afterTextChanged(Editable editable) {
                SharedPreferences.Editor edit = sharedPreferences.edit();
                edit.putString(AppConstants.APP_SHAREDPREF_SERVER_URL, editable.toString().replaceAll("\r", "").replaceAll("\n", ""));
                edit.commit();
            }
        });
        Button reset = this.findViewById(R.id.buttonReset);
        reset.setOnClickListener(view -> {
            username.setText("");
            password.setText("");
        });
        Button login = this.findViewById(R.id.buttonLogin);
        login.setOnClickListener(view -> {
            if (username.getText().length() != 0 && password.getText().length() != 0) {
                APIManagerImpl api = new APIManagerImpl(this,
                        !sharedPreferences.getString(AppConstants.APP_SHAREDPREF_SERVER_URL, "").equals("") ?
                            sharedPreferences.getString(AppConstants.APP_SHAREDPREF_SERVER_URL, "") :
                            AppConstants.APP_SERVER_URL
                        , AppConstants.APP_DEBUG);
                api.postLogin2(username.getText().toString(), password.getText().toString(), new APIManagerInterface.PostLogin2Lsn() {
                    @Override
                    public void onStart() {
                        progressLayout.setVisibility(View.VISIBLE);
                    }
                    @Override
                    public void onSuccess(User2Token token) {
                        progressLayout.setVisibility(View.GONE);
                        SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.APP_SHAREDPREF, MODE_PRIVATE);
                        SharedPreferences.Editor edit = sharedPreferences.edit();
                        edit.putInt(AppConstants.APP_SHAREDPREF_USERID, token.getUserid());
                        edit.putString(AppConstants.APP_SHAREDPREF_USERNAME, token.getUsername());
                        edit.commit();
                        AlertDialog.Builder builderSingle = new AlertDialog.Builder(LoginActivity.this);
                        builderSingle.setTitle("請選擇業務：");
                        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(LoginActivity.this, android.R.layout.select_dialog_singlechoice);
                        for (User2Token.Token t: token.getTokens()) {
                            arrayAdapter.add(t.getOrgName());
                        }
                        builderSingle.setNegativeButton("取消", (dialog, which) -> dialog.dismiss());

                        builderSingle.setAdapter(arrayAdapter, (dialog, which) -> {
                            edit.putString(AppConstants.APP_SHAREDPREF_USERAT, token.getTokens().get(which).getRequesttoken());
                            edit.putInt(AppConstants.APP_SHAREDPREF_USEROID, token.getTokens().get(which).getOrgid());
                            edit.putString(AppConstants.APP_SHAREDPREF_USERORG, token.getTokens().get(which).getOrgName());
                            edit.commit();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            LoginActivity.this.finish();
                        });
                        builderSingle.show();
                    }
                    @Override
                    public void onFailure(int statusCode, String msg) {
                        progressLayout.setVisibility(View.GONE);
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG);
                    }
                });
            }
        });
        server.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                server.setText(server.getText().toString().replaceAll("\r", "").replaceAll("\n", ""));
                login.requestFocus();
                return true;
            }
            return false;
        });
    }
}