package com.example.tp_camera;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import android.widget.Toast;

public class SmsReceivedReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceivedReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            return;
        }

        Bundle extras = intent.getExtras();
        if (extras == null) {
            return;
        }

        Object[] pdus = (Object[]) extras.get("pdus");
        String format = extras.getString("format");
        if (pdus == null) {
            return;
        }

        for (Object pdu : pdus) {
            SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdu, format);
            String sender = sms.getDisplayOriginatingAddress();
            String body = sms.getDisplayMessageBody();
            Log.d(TAG, "SMS from " + sender + ": " + body);
            Toast.makeText(context, "SMS from " + sender + ": " + body, Toast.LENGTH_SHORT).show();
        }
    }
}
