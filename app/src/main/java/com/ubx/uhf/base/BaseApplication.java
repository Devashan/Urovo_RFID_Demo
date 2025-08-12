package com.ubx.uhf.base;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.device.ScanManager;
import android.device.scanner.configuration.PropertyID;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import com.ubx.uhf.R;
import com.ubx.uhf.fragment.TagScanFragment;
import com.ubx.uhf.utils.ToastUtil;
import com.ubx.usdk.RFIDSDKManager;
import com.ubx.usdk.USDKManager;
import com.ubx.usdk.listener.GripStateListener;
import com.ubx.usdk.listener.InitListener;
import com.ubx.usdk.rfid.RFIDGripManager;
import com.ubx.usdk.rfid.RfidManager;
import com.ubx.usdk.util.LogUtils;


public class BaseApplication extends Application {
    private static Context mContext;
    private int countActivity = 0;
    //是否进入后台
    private boolean isBackground = false;

    private String TAG = BaseApplication.class.getSimpleName();

    private static RfidManager rfidManager;

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = this;
        ToastUtil.init(mContext);
        //监听应用进入后台回到前台
        initBackgroundCallBack();
        initRfid();
    }



    public void initRfid() {

        RFIDSDKManager.getInstance().power(true);//true:模块上电  false:模块下电


        new Thread(new Runnable() {
            @Override
            public void run() {
                SystemClock.sleep(1500);

                boolean status =  RFIDSDKManager.getInstance().connect();

                Log.i(TAG, "initRfid()  status : "+status);
                if ( status) {
                    rfidManager = RFIDSDKManager.getInstance().getRfidManager();
                }else {
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        ToastUtil.toast(status?"RFID初始化成功":"RFID初始化失败");
                    }
                });

            }
        }).start();


    }

    public static RfidManager getRFIDManager() {
        return rfidManager;
    }

    public static Context getContext() {
        return mContext;
    }


    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.i(TAG, "onTerminate()");
        rfidManager = null;
    }

    private void initBackgroundCallBack() {
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {

            }

            @Override
            public void onActivityStarted(Activity activity) {
                countActivity++;
                if (countActivity == 1 && isBackground) {
                    Log.i(TAG, "RFIDDemo 进入前台");
                    isBackground = false;

                    //关闭手柄按键处触发扫描头出光，长距设备，开启手柄按钮控制扫描头出光（Long distance device, open the handle button to control the scanning head light）
                    RFIDSDKManager.getInstance().enableScanHead(false);
                    //说明应用重新进入了前台
                    RFIDSDKManager.getInstance().init(new InitListener() {
                        @Override
                        public void onStatus(boolean status) {
                            Log.i(TAG, "initRfid()  status : "+status);
                            if ( status) {
                                rfidManager = RFIDSDKManager.getInstance().getRfidManager();
                            }else {
                            }
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    ToastUtil.toast(status?"RFID初始化成功":"RFID初始化失败");
                                }
                            });
                        }
                    });
                }

            }

            @Override
            public void onActivityResumed(Activity activity) {

            }

            @Override
            public void onActivityPaused(Activity activity) {

            }

            @Override
            public void onActivityStopped(Activity activity) {
                countActivity--;
                if (countActivity <= 0 && !isBackground) {
                    Log.i(TAG, "RFIDDemo 进入后台");
                    isBackground = true;

                    //开启手柄按键处触发扫描头出光，长距设备，开启手柄按钮控制扫描头出光（Long distance device, open the handle button to control the scanning head light）
                    RFIDSDKManager.getInstance().enableScanHead(true);
                    //说明应用进入了后台
                    RFIDSDKManager.getInstance().disConnect();
                    RFIDSDKManager.getInstance().power(false);
                }

            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {

            }

            @Override
            public void onActivityDestroyed(Activity activity) {

            }
        });
    }



}
