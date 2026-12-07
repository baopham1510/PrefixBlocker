package com.example.prefixblocker

import android.telecom.Call
import android.telecom.CallScreeningService

class CallBlockService : CallScreeningService() {

    override fun onScreenCall(details: Call.Details) {
        // Chỉ xử lý cuộc gọi đến
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val number = details.handle?.schemeSpecificPart ?: ""
        val block = PrefixStore.isBlocked(this, number)

        val response = CallResponse.Builder()
            .setDisallowCall(block)        // không cho đổ chuông
            .setRejectCall(block)          // từ chối cuộc gọi
            .setSkipCallLog(block)         // không ghi vào nhật ký cuộc gọi
            .setSkipNotification(block)    // không hiện thông báo cuộc gọi nhỡ
            .build()

        respondToCall(details, response)
    }
}
