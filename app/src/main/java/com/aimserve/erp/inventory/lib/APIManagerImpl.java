package com.aimserve.erp.inventory.lib;

import android.content.Context;
import android.util.Log;

import com.aimserve.erp.inventory.model.BaseModel;
import com.aimserve.erp.inventory.model.Locator;
import com.aimserve.erp.inventory.model.Movement;
import com.aimserve.erp.inventory.model.Product;
import com.aimserve.erp.inventory.model.Receipt;
import com.aimserve.erp.inventory.model.Shipment;
import com.aimserve.erp.inventory.model.StockTake;
import com.aimserve.erp.inventory.model.User2Token;
import com.aimserve.erp.inventory.model.UserToken;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import cz.msebera.android.httpclient.Header;

public class APIManagerImpl extends APIManagerBaseImpl implements APIManagerInterface {

    public APIManagerImpl(Context context, String baseURL) {
        super(context, baseURL);
    }

    public APIManagerImpl(Context context, String baseURL, boolean debug) {
        super(context, baseURL, debug);
    }

    public APIManagerImpl(Context context, String baseURL, AsyncHttpClient client) {
        super(context, baseURL, client);
    }

    public APIManagerImpl(Context context, String baseURL, AsyncHttpClient client, boolean debug) {
        super(context, baseURL, client, debug);
    }

    public void postLogin(String username, String password, APIManagerInterface.PostLoginLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "Login");
        requestParams.add("username", username);
        requestParams.add("password", password);
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    UserToken token = mapper.readValue(responseString, UserToken.class);
                    if (token.getStatus() != 0) {
                        lsn.onFailure(token.getStatus(), token.getMsg());
                        return;
                    }
                    setUserId(token.getUserid());
                    setUserAccessToken(token.getRequesttoken());
                    lsn.onSuccess(token);
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    public void postLogin2(String username, String password, APIManagerInterface.PostLogin2Lsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "Login2");
        requestParams.add("username", username);
        requestParams.add("password", password);
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    User2Token token = mapper.readValue(responseString, User2Token.class);
                    if (token.getStatus() != 0) {
                        lsn.onFailure(token.getStatus(), token.getMsg());
                        return;
                    }
                    setUserId(token.getUserid());
//                    setUserAccessToken(token.getRequesttoken());
                    lsn.onSuccess(token);
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getProducts(String description, GetProductsLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getProducts");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("description", description != null ? description : "");
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Product product = mapper.readValue(responseString, Product.class);
                    if (product.getStatus() != 0) {
                        lsn.onFailure(product.getStatus(), product.getMsg());
                        return;
                    }
                    lsn.onSuccess(product.getProducts());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getLocators(GetLocatorsLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getLocators");
        requestParams.add("requesttoken", getUserAccessToken());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Locator locator = mapper.readValue(responseString, Locator.class);
                    if (locator.getStatus() != 0) {
                        lsn.onFailure(locator.getStatus(), locator.getMsg());
                        return;
                    }
                    lsn.onSuccess(locator.getLocators());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getReceipts(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetReceiptsLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getReceipts");
        requestParams.add("requesttoken", getUserAccessToken());
        if (filterDocId != null && filterDocId.length() > 0) {
            requestParams.add("documentno", filterDocId);
        }
        if (filterVendor != null && filterVendor.length() > 0) {
            requestParams.add("vendorname", filterVendor);
        }
        if (filterStartDate != null && filterStartDate.length() > 0) {
            requestParams.add("datefrom", filterStartDate);
        }
        if (filterEndDate != null && filterEndDate.length() > 0) {
            requestParams.add("dateto", filterEndDate);
        }
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    try {
                        JSONObject jo = new JSONObject(responseString);
                        if (jo.getInt("status") != 0) {
                            lsn.onFailure(jo.getInt("status"), jo.getString("msg"));
                            return;
                        }
                        List<Receipt> receipts = mapper.readValue(jo.getJSONArray("headers").toString(), new TypeReference<List<Receipt>>(){});
                        lsn.onSuccess(receipts);
                    } catch (JSONException je) {
                        lsn.onFailure(0, je.getLocalizedMessage());
                    }
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getReceiptLines(Integer receiptid, GetReceiptLinesLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getReceiptLines");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("receiptid", receiptid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Receipt receipt = mapper.readValue(responseString, Receipt.class);
                    if (receipt.getStatus() != 0) {
                        lsn.onFailure(receipt.getStatus(), receipt.getMsg());
                        return;
                    }
                    lsn.onSuccess(receipt, receipt.getLines());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postReceipt(Receipt receipt, PostReceiptLsn lsn) throws JsonProcessingException {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "submitReceipt");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("jsonData", new ObjectMapper().writeValueAsString(receipt));
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel rtn = mapper.readValue(responseString, BaseModel.class);
                    if (rtn.getStatus() != 0) {
                        lsn.onFailure(rtn.getStatus(), rtn.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getShipments(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetShipmentsLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getShipments");
        requestParams.add("requesttoken", getUserAccessToken());
        if (filterDocId != null && filterDocId.length() > 0) {
            requestParams.add("documentno", filterDocId);
        }
        if (filterVendor != null && filterVendor.length() > 0) {
            requestParams.add("vendorname", filterVendor);
        }
        if (filterStartDate != null && filterStartDate.length() > 0) {
            requestParams.add("datefrom", filterStartDate);
        }
        if (filterEndDate != null && filterEndDate.length() > 0) {
            requestParams.add("dateto", filterEndDate);
        }
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    try {
                        JSONObject jo = new JSONObject(responseString);
                        if (jo.getInt("status") != 0) {
                            lsn.onFailure(jo.getInt("status"), jo.getString("msg"));
                            return;
                        }
                        List<Shipment> shipments = mapper.readValue(jo.getJSONArray("headers").toString(), new TypeReference<List<Shipment>>(){});
                        lsn.onSuccess(shipments);
                    } catch (JSONException je) {
                        lsn.onFailure(0, je.getLocalizedMessage());
                    }
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getShipmentLines(Integer shipmentid, GetShipmentLinesLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getShipmentLines");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("shipmentid", shipmentid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Shipment shipment = mapper.readValue(responseString, Shipment.class);
                    if (shipment.getStatus() != 0) {
                        lsn.onFailure(shipment.getStatus(), shipment.getMsg());
                        return;
                    }
                    lsn.onSuccess(shipment, shipment.getLines());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postShipment(Shipment shipment, PostShipmentLsn lsn) throws JsonProcessingException {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "submitShipment");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("jsonData", new ObjectMapper().writeValueAsString(shipment));
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel rtn = mapper.readValue(responseString, BaseModel.class);
                    if (rtn.getStatus() != 0) {
                        lsn.onFailure(rtn.getStatus(), rtn.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getMovements(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetMovementsLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getMovements");
        requestParams.add("requesttoken", getUserAccessToken());
        if (filterDocId != null && filterDocId.length() > 0) {
            requestParams.add("documentno", filterDocId);
        }
        if (filterVendor != null && filterVendor.length() > 0) {
            requestParams.add("vendorname", filterVendor);
        }
        if (filterStartDate != null && filterStartDate.length() > 0) {
            requestParams.add("datefrom", filterStartDate);
        }
        if (filterEndDate != null && filterEndDate.length() > 0) {
            requestParams.add("dateto", filterEndDate);
        }
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    try {
                        JSONObject jo = new JSONObject(responseString);
                        if (jo.getInt("status") != 0) {
                            lsn.onFailure(jo.getInt("status"), jo.getString("msg"));
                            return;
                        }
                        List<Movement> movements = mapper.readValue(jo.getJSONArray("movements").toString(), new TypeReference<List<Movement>>(){});
                        lsn.onSuccess(movements);
                    } catch (JSONException je) {
                        lsn.onFailure(0, je.getLocalizedMessage());
                    }
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getMovementLines(Integer movementid, GetMovementLinesLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getMovementLines");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("movementid", movementid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Movement movement = mapper.readValue(responseString, Movement.class);
                    if (movement.getStatus() != 0) {
                        lsn.onFailure(movement.getStatus(), movement.getMsg());
                        return;
                    }
                    lsn.onSuccess(movement, movement.getOutLines(), movement.getInLines());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postMovement(String movementdate, PostMovement2Lsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "addNewMove");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("movementdate", movementdate);
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Movement movement = mapper.readValue(responseString, Movement.class);
                    if (movement.getStatus() != 0) {
                        lsn.onFailure(movement.getStatus(), movement.getMsg());
                        return;
                    }
                    lsn.onSuccess(movement);
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postMovement(Movement movement, PostMovementLsn lsn) throws JsonProcessingException {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "submitMovement");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("jsonData", new ObjectMapper().writeValueAsString(movement));
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel rtn = mapper.readValue(responseString, BaseModel.class);
                    if (rtn.getStatus() == null) {
                        lsn.onFailure(0, "");
                        return;
                    }
                    if (rtn.getStatus() != 0) {
                        lsn.onFailure(rtn.getStatus(), rtn.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getStockTakes(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetStockTakesLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getStockTakes");
        requestParams.add("requesttoken", getUserAccessToken());
        if (filterDocId != null && filterDocId.length() > 0) {
            requestParams.add("documentno", filterDocId);
        }
        if (filterVendor != null && filterVendor.length() > 0) {
            requestParams.add("vendorname", filterVendor);
        }
        if (filterStartDate != null && filterStartDate.length() > 0) {
            requestParams.add("datefrom", filterStartDate);
        }
        if (filterEndDate != null && filterEndDate.length() > 0) {
            requestParams.add("dateto", filterEndDate);
        }
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    try {
                        JSONObject jo = new JSONObject(responseString);
                        if (jo.getInt("status") != 0) {
                            lsn.onFailure(jo.getInt("status"), jo.getString("msg"));
                            return;
                        }
                        List<StockTake> stockTakes = mapper.readValue(jo.getJSONArray("stocktakes").toString(), new TypeReference<List<StockTake>>(){});
                        lsn.onSuccess(stockTakes);
                    } catch (JSONException je) {
                        lsn.onFailure(0, je.getLocalizedMessage());
                    }
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void getStockTakeLines(Integer stocktakeid, GetStockTakeLinesLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "getStockTakeLines");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("stocktakeid", stocktakeid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    StockTake stockTake = mapper.readValue(responseString, StockTake.class);
                    if (stockTake.getStatus() != 0) {
                        lsn.onFailure(stockTake.getStatus(), stockTake.getMsg());
                        return;
                    }
                    lsn.onSuccess(stockTake, stockTake.getLines());
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postStockTake(String stockTakeDate, String icNumber, PostStockTake2Lsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "addNewStockTake");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("stocktakedate", stockTakeDate);
        if (icNumber != null) requestParams.add("icnumber", icNumber);
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                Log.d("Tree", "postStockTake" + responseString);
                try {

                    StockTake stockTake = mapper.readValue(responseString, StockTake.class);
                    if (stockTake.getStatus() != 0) {
                        lsn.onFailure(stockTake.getStatus(), stockTake.getMsg());
                        return;
                    }
                    Log.d("Tree", "postStockTake success");
                    lsn.onSuccess(stockTake);
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

        @Override
    public void postStockTake(StockTake stockTake, PostStockTakeLsn lsn) throws JsonProcessingException {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "submitStockTake");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("jsonData", new ObjectMapper().writeValueAsString(stockTake));
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel rtn = mapper.readValue(responseString, BaseModel.class);
                    if (rtn.getStatus() != 0) {
                        lsn.onFailure(rtn.getStatus(), rtn.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postReceiptComplete(Integer receiptid, PostReceiptCompleteLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "completeReceipt");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("receiptid", receiptid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel baseModel = mapper.readValue(responseString, BaseModel.class);
                    if (baseModel.getStatus() != 0) {
                        lsn.onFailure(baseModel.getStatus(), baseModel.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postShipmentComplete(Integer shipmentid, PostShipmentCompleteLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "completeShipment");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("shipmentid", shipmentid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel baseModel = mapper.readValue(responseString, BaseModel.class);
                    if (baseModel.getStatus() != 0) {
                        lsn.onFailure(baseModel.getStatus(), baseModel.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

    @Override
    public void postMovementComplete(Integer movementid, PostMovementCompleteLsn lsn) {
        String URL = "/StockServlet";
        RequestParams requestParams = new RequestParams();
        requestParams.add("Type", "completeMovement");
        requestParams.add("requesttoken", getUserAccessToken());
        requestParams.add("userid", getUserId().toString());
        requestParams.add("movementid", movementid.toString());
        getClient().post(this.getBaseURL()+URL, requestParams, new TextHttpResponseHandler() {
            @Override
            public void onStart() {
                lsn.onStart();
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                debug(statusCode, headers, responseString);
                ObjectMapper mapper = new ObjectMapper();
                try {
                    BaseModel baseModel = mapper.readValue(responseString, BaseModel.class);
                    if (baseModel.getStatus() != 0) {
                        lsn.onFailure(baseModel.getStatus(), baseModel.getMsg());
                        return;
                    }
                    lsn.onSuccess();
                } catch (IOException e) {
                    lsn.onFailure(0, e.getLocalizedMessage());
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable e) {
                debug(statusCode, headers, responseString, e);
            }
        });
    }

}
