package com.aimserve.erp.inventory.lib;

import com.aimserve.erp.inventory.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface APIManagerInterface {

    void postLogin(String username, String password, PostLoginLsn lsn);
    interface PostLoginLsn {
        void onStart();
        void onSuccess(UserToken token);
        void onFailure(int statusCode, String msg);
    };

    void postLogin2(String username, String password, PostLogin2Lsn lsn);
    interface PostLogin2Lsn {
        void onStart();
        void onSuccess(User2Token token);
        void onFailure(int statusCode, String msg);
    };

    void getProducts(String description, GetProductsLsn lsn);
    interface GetProductsLsn {
        void onStart();
        void onSuccess(List<ProductLine> products);
        void onFailure(int statusCode, String msg);
    }

    void getLocators(GetLocatorsLsn lsn);
    interface GetLocatorsLsn {
        void onStart();
        void onSuccess(List<LocatorLine> locators);
        void onFailure(int statusCode, String msg);
    }

    void getReceipts(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetReceiptsLsn lsn);
    interface GetReceiptsLsn {
        void onStart();
        void onSuccess(List<Receipt> receipts);
        void onFailure(int statusCode, String msg);
    }

    void getReceiptLines(Integer receiptid, GetReceiptLinesLsn lsn);
    interface GetReceiptLinesLsn {
        void onStart();
        void onSuccess(Receipt receipt, List<ReceiptLine> lines);
        void onFailure(int statusCode, String msg);
    }

    void postReceipt(Receipt receipt, PostReceiptLsn lsn) throws JsonProcessingException;
    interface PostReceiptLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void getShipments(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate,  GetShipmentsLsn lsn);
    interface GetShipmentsLsn {
        void onStart();
        void onSuccess(List<Shipment> shipments);
        void onFailure(int statusCode, String msg);
    }

    void getShipmentLines(Integer shipmentid, GetShipmentLinesLsn lsn);
    interface GetShipmentLinesLsn {
        void onStart();
        void onSuccess(Shipment shipment, List<ShipmentLine> lines);
        void onFailure(int statusCode, String msg);
    }

    void postShipment(Shipment shipment, PostShipmentLsn lsn) throws JsonProcessingException;
    interface PostShipmentLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void getMovements(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetMovementsLsn lsn);
    interface GetMovementsLsn {
        void onStart();
        void onSuccess(List<Movement> movements);
        void onFailure(int statusCode, String msg);
    }

    void getMovementLines(Integer movementid, GetMovementLinesLsn lsn);
    interface GetMovementLinesLsn {
        void onStart();
        void onSuccess(Movement movement, List<MovementLine> outLines, List<MovementLine> InLines);
        void onFailure(int statusCode, String msg);
    }

    void postMovement(Movement movement, PostMovementLsn lsn) throws JsonProcessingException;
    interface PostMovementLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void postMovement(String movementdate, PostMovement2Lsn lsn);
    interface PostMovement2Lsn {
        void onStart();
        void onSuccess(Movement movement);
        void onFailure(int statusCode, String msg);
    }

    void getStockTakes(String filterDocId, String filterVendor, String filterStartDate, String filterEndDate, GetStockTakesLsn lsn);
    interface GetStockTakesLsn {
        void onStart();
        void onSuccess(List<StockTake> stocktakes);
        void onFailure(int statusCode, String msg);
    }

    void getStockTakeLines(Integer stocktakeid, GetStockTakeLinesLsn lsn);
    interface GetStockTakeLinesLsn {
        void onStart();
        void onSuccess(StockTake stockTake, List<StockTakeLine> lines);
        void onFailure(int statusCode, String msg);
    }
    void postStockTake(StockTake stockTake, PostStockTakeLsn lsn) throws JsonProcessingException;
    interface PostStockTakeLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void postStockTake(String stockTakeDate, String icNumber, PostStockTake2Lsn lsn);
    interface PostStockTake2Lsn {
        void onStart();
        void onSuccess(StockTake stockTake);
        void onFailure(int statusCode, String msg);
    }

    void postReceiptComplete(Integer receiptid, PostReceiptCompleteLsn lsn);
    interface PostReceiptCompleteLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void postShipmentComplete(Integer shipmentid, PostShipmentCompleteLsn lsn);
    interface PostShipmentCompleteLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }

    void postMovementComplete(Integer movementid, PostMovementCompleteLsn lsn);
    interface PostMovementCompleteLsn {
        void onStart();
        void onSuccess();
        void onFailure(int statusCode, String msg);
    }
}
