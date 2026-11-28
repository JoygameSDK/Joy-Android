package com.sdklab.demo;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.joysdk.JoySDK;
import com.joysdk.libs.AlertMessage;
import com.joysdk.libs.JLoading;
import com.joysdk.libs.JWebPopupManager;
import com.joysdk.libs.LogManager;
import com.joysdk.libs.SdkUtils;
import com.joysdk.libs.versionchecker.VersionChecker;
import com.joysdk.model.entity.MaintenanceListener;
import com.joysdk.model.entity.PageListener;
import com.joysdk.model.entity.PaymentListener;
import com.joysdk.model.entity.ProductObject;
import com.joysdk.model.entity.SdkData;
import com.joysdk.model.entity.UserListener;
import com.joysdk.model.enums.PageType;
import com.joysdk.model.enums.PaidType;
import com.joysdk.screen.LoadingDialogFragment;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private ScrollView layoutMain   = null;
    private ScrollView layoutIAP    = null;
    private LinearLayout layoutButtonIAP = null;
    //
    private Button      mBtnLogin       = null;
    private ImageButton mBtnLogout      = null;
    private TextView    mTxtUID         = null;
    private EditText mTxtProductId         = null;
    private EditText mTxtProductAmount         = null;
    //
    private Button mBtnIAP          = null;
    private Button mBtnIAPCancel    = null;
    //
    private Button mBtnTracking     = null;
    //
    private Button mBtnEnterGame     = null;
    private Button mBtnUpdateInfo     = null;

    //
    private boolean isLoaded        = false;
    //value after login success
    private String mUserID;
    private String mUserName;
    private final int REQUEST_CODE = 101;

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_CODE: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // allow - you can use
                    //...
                } else {
                    //deny - you can not use
                    //...
                }
                return;
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        SdkData.getInstance().isDv = true;
        setContentView(R.layout.activity_main_demo);
        // init SDK
        LogManager.setDebugEnabled(true);
        JoySDK.getInstance().initSdk(this);
//        JoySDK.getInstance().showSignIn(this, new UserListener() {
//            @Override
//            public void onSignInInfo(String userId, String username, String name, String accessToken) {
//                mUserID         = userId;
//                mUserName       = username;
//                //
//                mBtnLogin.setVisibility(View.GONE);
//                layoutMain.setVisibility(View.VISIBLE);
//            }
//
//            @Override
//            public void onSignOut() {
//
//            }
//
//            @Override
//            public void onFail(int code, String message) {
//
//            }
//        });
        Utility.printKeyHash(this);

        ///
        layoutMain = (ScrollView) findViewById(R.id.scrollView);
        layoutIAP  = (ScrollView) findViewById(R.id.layout_iap);
        layoutIAP.setVisibility(View.GONE);
        layoutMain.setVisibility(View.GONE);

        mTxtUID    = (TextView) findViewById(R.id.txt_uID);
        mTxtUID.setText("MySDK");
        //for login
        mBtnLogin = (Button) findViewById(R.id.btnVaoGame);
        mBtnLogin.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Activity context = MainActivity.this;
                showSignIn(context);
                try {
                    Thread.sleep(5000); // ngủ 2 giây = 2000 ms
                    showSignIn(context);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        //for logout
        mBtnLogout = (ImageButton) findViewById(R.id.btn_logout);
        mBtnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                JoySDK.getInstance().logout(MainActivity.this);
//                JoySDK.getInstance().switchAccount(MainActivity.this);
                mBtnLogin.setVisibility(View.VISIBLE);
                layoutMain.setVisibility(View.GONE);
            }
        });

        mBtnTracking = (Button) findViewById(R.id.btn_tracking_gamer);
        mBtnTracking.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {


                ///TEST Call AF Tracking
                try {
                    String roleId = "roleid_123";
                    //create role
                    JoySDK.tracking().createRole(roleId);
                    //tutorial complete
                    JoySDK.tracking().tutorialCompleted();
                    //game call checkout
                    JoySDK.tracking().purchaseCheckOut();
                    //paid
                    JoySDK.tracking().paid(PaidType.FIRST);
                    JoySDK.tracking().paid(PaidType.WEEK);
                    JoySDK.tracking().paid(PaidType.MONTH);
                    JoySDK.tracking().paid(PaidType.BATTLE_PASS);
                    //level up
                    JoySDK.tracking().levelUp(10);
                    JoySDK.tracking().levelUp(20);
                    JoySDK.tracking().levelUp(30);
                    //vip level up
                    JoySDK.tracking().vipLevelUp(1);
                    JoySDK.tracking().vipLevelUp(2);
                    JoySDK.tracking().vipLevelUp(3);
                    //retention day
                    JoySDK.tracking().retention(1);
                    JoySDK.tracking().retention(3);
                    //join guild
                    JoySDK.tracking().joinGuild();
                    //stage complete
                    JoySDK.tracking().stageComplete(); // default 1 day
                    JoySDK.tracking().stageComplete(2); //2 day


                    //custom tracking
                    JoySDK.tracking().trackingEvent("event_name");
                    JSONObject j = new JSONObject();
                    j.put("character", "CharacterName");
                    j.put("server", "ServerID");
                    JoySDK.tracking().trackingEvent("event_name", j);
                } catch (Exception error) {

                }
            }
        });


        mBtnEnterGame = (Button) findViewById(R.id.btn_enter_game);
        mBtnEnterGame.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                /*JoySDK.dialog().show(MainActivity.this, new MaintenanceListener() {
                    @Override
                    public void onOpen() {

                    }
                });*/
                //Floating18PlusSDK.setRedDotVisible(true);
                //Floating18PlusSDK.setAutoFadeEnabled(true);
                JoySDK.dialog().maintenance(MainActivity.this, new MaintenanceListener() {
                    @Override
                    public void onOpen() {
                        SdkUtils.showAlertMessage(MainActivity.this, "Vào game thành công");
                    }
                });
            }
        });




        mBtnUpdateInfo = (Button) findViewById(R.id.btn_update_info);
        mBtnUpdateInfo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                JoySDK.dialog().foneVerify(MainActivity.this, new MaintenanceListener() {
                    @Override
                    public void onOpen() {
                        Log.d("MainActivity", "Verified");
                    }
                });
            }
        });

        //for IAP
        mBtnIAP = (Button) findViewById(R.id.btn_payment_iap);
        mTxtProductId = (EditText) findViewById(R.id.txt_product_id);
        mTxtProductAmount = (EditText) findViewById(R.id.txt_product_amount);
        mBtnIAP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callIAP();
            }
        });

        //request
        mBtnLogin = (Button) findViewById(R.id.btnVaoGame);
        mBtnLogin.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Activity context = MainActivity.this;
                showSignIn(context);
            }
        });

        //for
        Button mBtnRQ = (Button) findViewById(R.id.btn_permission);
        mBtnRQ.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*
                mVmgeSDK.requestPermission(MainActivity.this, new String[]{
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO}, REQUEST_CODE);

                 */
            }
        });
        mBtnRQ.setVisibility(View.GONE);

        mBtnIAPCancel = (Button) findViewById(R.id.btn_iap_cancel);
        mBtnIAPCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                layoutIAP.setVisibility(View.GONE);
            }
        });
        layoutButtonIAP = (LinearLayout)findViewById(R.id.layout_iap_button);
    }

    private  void showSignIn(Activity activity) {
        /*AlertMessage
                .getInstance()
                .setIcon(AlertMessage.IconType.LOADING)
                .setMessage("Đang tải dữ liệu...")
                .closeAfterSeconds(4000)
                .closeWhenClick()
                .closeCallback(() -> Log.d("Alert", "Dialog closed"))
                .show(MainActivity.this);*/
        JoySDK.getInstance().showSignIn(activity, new UserListener() {
            @Override
            public void onSignInInfo(String userId, String username, String name, String accessToken) {
                mUserID = userId;
                mUserName = username;
                //
                mBtnLogin.setVisibility(View.GONE);
                layoutMain.setVisibility(View.VISIBLE);
                Log.d("login ok", accessToken);
                SdkData.getInstance().isOpenPopupUpdateInfoAndroid = true;
            }

            @Override
            public void onSignOut() {
                mBtnLogin.setVisibility(View.VISIBLE);
                layoutMain.setVisibility(View.GONE);
                Log.d("onSignOut", "onSignOut123");
            }

            @Override
            public void onFail(int code, String message) {

            }
        });
        LogManager.setDebugEnabled(true);
        /*
        JoySDK.toPage(this, PageType.REVIEW, new PageListener() {
            @Override
            public void onCompleted() {

            }
        });*/
        /*JoySDK.getInstance().maintenance(new MaintenanceListener() {
            @Override
            public void onOpen() {
                // popup ko mở
            }
        });*/

    }

    private void callIAP() {
        JoySDK.getInstance().initSdk(this);
        String productId = String.valueOf(mTxtProductId.getText());
        String productAmount = String.valueOf(mTxtProductAmount.getText());
        if (productId.isEmpty()) {
            SdkUtils.showAlertMessage(MainActivity.this, "Vui lòng nhập ProductID");
            return;
        }
        ProductObject productObject = new ProductObject();
        productObject.packageName = "com.sdklab.demo";
        productObject.productId = productId;
        //productObject.productId = "com.thieunutienhoa.idle.joy.pack25000";
        productObject.amount = productAmount;
        productObject.orderId = Utility.getInstance().randomString(10); //random string your
        productObject.serverId       = "s1";
        productObject.roleId    = "role_ididid";
        productObject.extraInfo    = "role_ididid|extra";
        productObject.logData = "abcxyz ykklm";
        JoySDK.getInstance().payment(this, productObject, new PaymentListener() {
            @Override
            public void onSuccess(String message)  {
                SdkUtils.showAlertMessage(MainActivity.this, message);
                Log.d("payment onSuccess", message);
                SdkData.getInstance().isOpenPopupUpdateInfoAndroid = true;
            }

            @Override
            public void onFail(String message) {
                Log.d("payment onFail", message);
            }
        });
    }

    @Override
    protected void onPause() {
        /*
        if(mVmgeSDK != null)
            mVmgeSDK.VmgeSDKOnPause();

         */
        super.onPause();
    }

    @Override
    protected void onResume() {
        /*
        if(mVmgeSDK != null)
            mVmgeSDK.VmgeSDKOnResume();

         */
        super.onResume();
    }

    // We're being destroyed. It's important to dispose of the helper here!
    @Override
    public void onDestroy() {// very important
        /*
        if (mVmgeSDK != null)
            mVmgeSDK.VmgeSDKOnDestroy();

         */
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        JoySDK.getInstance().onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }
}
