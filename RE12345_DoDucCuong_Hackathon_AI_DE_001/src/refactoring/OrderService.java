package refactoring;


import java.util.List;

public class OrderService {
    private final List<CheckoutStep> pipeline;
    private final EventPublisher eventPublisher;

    // Toàn bộ pipeline và cấu hình được Inject từ ngoài vào thông qua file cấu hình (IoC)
    public OrderService(List<CheckoutStep> pipeline, EventPublisher eventPublisher) {
        this.pipeline = pipeline;
        this.eventPublisher = eventPublisher;
    }

    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        // Khởi tạo ngữ cảnh giao dịch
        CheckoutContext context = new CheckoutContext(cart, user, paymentMethod, voucherCode);

        // 1. Chạy qua toàn bộ luồng tính toán (Tính tiền gốc -> Áp dụng Voucher)
        for (CheckoutStep step : pipeline) {
            step.execute(context);
        }

        // 2. Phát sự kiện yêu cầu thanh toán (Hệ thống thanh toán tự xử lý)
        eventPublisher.publish(new PaymentRequiredEvent(context));

        // 3. Sau khi thanh toán thành công, phát sự kiện Thông báo đơn hàng hoàn tất
        Order order = context.getOrder();
        eventPublisher.publish(new OrderPlacedEvent(order, user));

        return order;
    }
}