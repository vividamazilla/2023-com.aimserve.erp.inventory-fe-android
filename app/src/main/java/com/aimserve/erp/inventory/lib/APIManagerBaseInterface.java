package com.aimserve.erp.inventory.lib;

import com.loopj.android.http.AsyncHttpClient;

public interface APIManagerBaseInterface {

    public String getBaseURL();

    public void setBaseURL(String baseURL);

    public AsyncHttpClient getClient();

    public void setClient(AsyncHttpClient client);

    public boolean getDebug();

    public void setDebug(boolean debug);
}
