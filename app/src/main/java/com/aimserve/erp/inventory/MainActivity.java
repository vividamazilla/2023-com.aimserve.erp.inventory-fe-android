package com.aimserve.erp.inventory;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.databinding.ActivityMainBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.ui.HomeFragment;
import com.aimserve.erp.inventory.ui.MovementDetailFragment;
import com.aimserve.erp.inventory.ui.MovementFragment;
import com.aimserve.erp.inventory.ui.ReceiptDetailFragment;
import com.aimserve.erp.inventory.ui.ReceiptFragment;
import com.aimserve.erp.inventory.ui.ShipmentDetailFragment;
import com.aimserve.erp.inventory.ui.ShipmentFragment;
import com.aimserve.erp.inventory.ui.StockTakeDetailFragment;
import com.aimserve.erp.inventory.ui.StockTakeFragment;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    AppBarConfiguration mAppBarConfiguration;
    ActivityMainBinding binding;

    APIManagerImpl api;
    FrameLayout progressLayout;
    Fragment currentFragment;

    Menu menu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);
//        binding.appBarMain.fab.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
//                        .setAction("Action", null).show();
//            }
//        });
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_receipt, R.id.nav_shipment, R.id.nav_movement, R.id.nav_stocktake)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        progressLayout = findViewById(R.id.progressLayoutMain);
        api = new APIManagerImpl(this, AppConstants.APP_SERVER_URL, AppConstants.APP_DEBUG);
        api.setDebug(false);
        onCreateGetLocators();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        this.menu = menu;
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_create) {
            if (currentFragment instanceof MovementFragment) {
                ((MovementFragment) currentFragment).createDateset();
            }
            return true;
        }
        if (id == R.id.action_complete) {
            if (currentFragment instanceof ReceiptDetailFragment) {
                ((ReceiptDetailFragment)currentFragment).submitDateset();
            }
            if (currentFragment instanceof ShipmentDetailFragment) {
                ((ShipmentDetailFragment)currentFragment).submitDateset();
            }
            if (currentFragment instanceof MovementDetailFragment) {
                ((MovementDetailFragment)currentFragment).submitDateset();
            }
            if (currentFragment instanceof StockTakeDetailFragment) {
                ((StockTakeDetailFragment)currentFragment).submitDateset();
            }
            return true;
        }
        if (id == R.id.action_settings) {
            return true;
        }
        if (id == R.id.action_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public APIManagerImpl getAPIManager() {
        return api;
    }

    public void onCreateGetLocators() {
        api.getLocators(new APIManagerInterface.GetLocatorsLsn() {
            @Override
            public void onStart() {
                progressLayout.setVisibility(View.VISIBLE);
            }
            @Override
            public void onSuccess(List<LocatorLine> locators) {
                progressLayout.setVisibility(View.VISIBLE);
                SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.APP_SHAREDPREF, MODE_PRIVATE);
                SharedPreferences.Editor edit = sharedPreferences.edit();
                try {
                    edit.putString(AppConstants.APP_SHAREDPREF_LOCATORS_JSON, new ObjectMapper().writeValueAsString(locators));
                    edit.commit();
                } catch (JsonProcessingException e) {
                    toggleDialog(e.getLocalizedMessage(), false);
                    e.printStackTrace();
                }
                onCreateGetProducts();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                progressLayout.setVisibility(View.VISIBLE);
                toggleDialog(msg, false);
                onCreateGetProducts();
            }
        });
    }

    public void onCreateGetProducts() {
        api.getProducts("", new APIManagerInterface.GetProductsLsn() {
            @Override
            public void onStart() {
                progressLayout.setVisibility(View.VISIBLE);
            }
            @Override
            public void onSuccess(List<ProductLine> products) {
                progressLayout.setVisibility(View.VISIBLE);
                SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.APP_SHAREDPREF, MODE_PRIVATE);
                SharedPreferences.Editor edit = sharedPreferences.edit();
                try {
                    edit.putString(AppConstants.APP_SHAREDPREF_PRODYCTS_JSON, new ObjectMapper().writeValueAsString(products));
                    edit.commit();
                } catch (JsonProcessingException e) {
                    toggleDialog(e.getLocalizedMessage(), false);
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                progressLayout.setVisibility(View.VISIBLE);
                toggleDialog(msg, false);
            }
        });
    }

    public void toggleProgress(int visibility) {
        progressLayout.setVisibility(visibility);
    }

    public void toggleFragment(Fragment fragment) {
        if (this.menu == null) return;
        currentFragment = fragment;
        if (fragment instanceof HomeFragment) menu.findItem(R.id.action_complete).setVisible(false);
        if (fragment instanceof HomeFragment) menu.findItem(R.id.action_create).setVisible(false);

        if (fragment instanceof ReceiptFragment) menu.findItem(R.id.action_complete).setVisible(false);
        if (fragment instanceof ShipmentFragment) menu.findItem(R.id.action_complete).setVisible(false);
        if (fragment instanceof MovementFragment) menu.findItem(R.id.action_complete).setVisible(false);
        if (fragment instanceof StockTakeFragment) menu.findItem(R.id.action_complete).setVisible(false);
        if (fragment instanceof ReceiptDetailFragment) menu.findItem(R.id.action_complete).setVisible(true);
        if (fragment instanceof ShipmentDetailFragment) menu.findItem(R.id.action_complete).setVisible(true);
        if (fragment instanceof MovementDetailFragment) menu.findItem(R.id.action_complete).setVisible(true);
        if (fragment instanceof StockTakeDetailFragment) menu.findItem(R.id.action_complete).setVisible(true);

        if (fragment instanceof ReceiptFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof ShipmentFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof MovementFragment) menu.findItem(R.id.action_create).setVisible(true);
        if (fragment instanceof StockTakeFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof ReceiptDetailFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof ShipmentDetailFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof MovementDetailFragment) menu.findItem(R.id.action_create).setVisible(false);
        if (fragment instanceof StockTakeDetailFragment) menu.findItem(R.id.action_create).setVisible(false);
    }

    public void toggleDialog(String msg, boolean success) {
        new AlertDialog.Builder(this)
                .setTitle(success ? "成功" : "錯誤")
                .setMessage(msg)
                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        //
                    }
                })
                .setIcon(success ? android.R.drawable.ic_dialog_info : android.R.drawable.ic_dialog_alert)
                .show();
    }

    public void toggleToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}