package com.sadaqat.app.data.model

/** طرق استلام/دفع الأموال. */
object PaymentMethods {
    const val CASH = "نقدي"
    const val INSTAPAY = "انستا باي"
    const val BANK = "تحويل بنكي"
    const val WALLET = "محفظة"

    val all = listOf(CASH, INSTAPAY, BANK, WALLET)
}
