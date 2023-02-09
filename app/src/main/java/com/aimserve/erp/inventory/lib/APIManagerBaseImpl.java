package com.aimserve.erp.inventory.lib;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.aimserve.erp.inventory.constants.AppConstants;
import com.loopj.android.http.AsyncHttpClient;

import cz.msebera.android.httpclient.Header;

public class APIManagerBaseImpl implements APIManagerBaseInterface{
    private Context context;
    private String baseURL;
    private Integer userId;
    private String userAccessToken;
    private AsyncHttpClient client;
    private final String LOG_TAG = "APIManagerBaseImpl";
    private boolean LOG_DEBUG = false;

    public APIManagerBaseImpl(Context context, String baseURL) {
        this.context = context;
        this.baseURL = baseURL;
        this.client = new AsyncHttpClient();
    }

    public APIManagerBaseImpl(Context context, String baseURL, boolean debug) {
        this.context = context;
        this.baseURL = baseURL;
        this.client = new AsyncHttpClient();
        this.LOG_DEBUG = debug;
    }

    public APIManagerBaseImpl(Context context, String baseURL, AsyncHttpClient client) {
        this.context = context;
        this.baseURL = baseURL;
        this.client = client;
    }

    public APIManagerBaseImpl(Context context, String baseURL, AsyncHttpClient client, boolean debug) {
        this.context = context;
        this.baseURL = baseURL;
        this.client = client;
        this.LOG_DEBUG = debug;
    }

    public String getBaseURL() {
        return baseURL;
    }

    public void setBaseURL(String baseURL) {
        this.baseURL = baseURL;
    }

    public Integer getUserId() {
        if (userId == null) {
            userId = context.getSharedPreferences(AppConstants.APP_SHAREDPREF, Context.MODE_PRIVATE).getInt(AppConstants.APP_SHAREDPREF_USERID, 0);
        }
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserAccessToken() {
        if (userAccessToken == null) {
            userAccessToken = context.getSharedPreferences(AppConstants.APP_SHAREDPREF, Context.MODE_PRIVATE).getString(AppConstants.APP_SHAREDPREF_USERAT, null);
        }
        return userAccessToken;
    }

    public void setUserAccessToken(String userAccessToken) {
        this.userAccessToken = userAccessToken;
    }

    public AsyncHttpClient getClient() {
        return client;
    }

    public void setClient(AsyncHttpClient client) {
        this.client = client;
    }

    public boolean getDebug() {
        return LOG_DEBUG;
    }

    public void setDebug(boolean debug) {
        this.LOG_DEBUG = debug;
    }


    void debug(int statusCode, Header[] headers, String responseString) {
        if (!LOG_DEBUG) return;
        debugStatusCode(LOG_TAG, statusCode);
        debugHeaders(LOG_TAG, headers);
        debugResponse(LOG_TAG, responseString);
    }

    void debug(int statusCode, Header[] headers, String responseString, Throwable e) {
        if (!LOG_DEBUG) return;
        debugStatusCode(LOG_TAG, statusCode);
        debugHeaders(LOG_TAG, headers);
        debugResponse(LOG_TAG, responseString);
        debugThrowable(LOG_TAG, e);
    }

    private void debugHeaders(String tag, Header[] headers) {
        if (headers != null) {
            StringBuffer hs = new StringBuffer();
            for (Header h: headers) {
                hs.append(h.getName()).append("=").append(h.getValue()).append(",");
            }
            Log.d(LOG_TAG, hs.toString());
        }
    }
    private void debugStatusCode(String tag, Integer code) {
        Log.d(LOG_TAG, "HTTP return code: " + code);
    }
    private void debugResponse(String tag, String response) {
        if (response != null) {
            Log.d(LOG_TAG, "HTTP return response: " + response);
        }
    }
    private void debugThrowable(String tag, Throwable e) {
        Log.e(LOG_TAG, "HTTP return exception: " + e.getMessage());
        e.printStackTrace();
    }
}
