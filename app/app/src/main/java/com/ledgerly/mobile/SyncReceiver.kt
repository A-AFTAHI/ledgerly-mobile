package com.ledgerly.mobile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (isOrderedBroadcast) {
            setResultData(ServiceLocator.session.token)
        }
    }
}
