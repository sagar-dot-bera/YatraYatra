package com.example.yatrayatra.model

data class FlightBook(
    val flightDetail: FlightSearch = FlightSearch(),
    val billingDetail: BillingDetail = BillingDetail(),
    val bookingId: String = "",

)

data class BillingDetail(
    val billingAddress: String = "",
    val billingCity: String = "",
    val billingState: String = "",
    val billingPincode: String = "",
    val billingEmail: String = "",
    val billingPhoneNumber: String = "",
    val billingDate: String = "",
    var paymentDetail: PaymentDetail = PaymentDetail()
)

data class PaymentDetail(
    val transactionId: String = "",
    val merchantId: String = "",
    val amount: String = "",
    val paymentStatus: String = "",
    val merchantUserId: String = "",
)