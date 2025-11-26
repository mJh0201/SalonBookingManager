package util;

public class StatusConst {
	// 예약 상태, 결제 상태에서 사용할 상태 값 모음
	
	// 예약
    public static final String RESERVE_BOOKED = "BOOKED";
    public static final String RESERVE_COMPLETED = "COMPLETED";
    public static final String RESERVE_CANCELLED = "CANCELLED";

    // 결제
    public static final String PAYMENT_PENDING = "PENDING";
    public static final String PAYMENT_PAID = "PAID";
    public static final String PAYMENT_CANCEL = "CANCEL";
    public static final String PAYMENT_REFUND = "REFUND";

}
