package com.inventariopro.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class WarrantyBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        WarrantyNotifications.scheduleAll(context);
    }
}
