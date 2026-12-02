package com.ledgerly.mobile

import android.app.Application

class LedgerlyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
