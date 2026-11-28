package com.noor.islam;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        c.startForegroundService(new Intent(c, AdhanService.class)
                .putExtra("sound", i.getStringExtra("sound"))
                .putExtra("name", i.getStringExtra("name")));
    }
}
