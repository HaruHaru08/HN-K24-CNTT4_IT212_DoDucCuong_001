Phần 1:
Prompt 1:Bạn là Chuyên gia về Java trong lĩnh vực ngân hàng
Đoạn code dưới đây đang vi phạm nghiêm trọng các nguyên tắc thiết kế phân mềm (đặc biệt là Open/Closed Principle).Bạn hãy tái cấu trúc lại đoạn code dưới đây public class OrderService {
    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        if (user.getStatus() != 1) throw new RuntimeException("User locked");
        
        double total = 0;
        for (Item i : cart.getItems()) {
            total += i.getPrice() * i.getQuantity();
        }
        
        if (voucherCode != null) {
            if (voucherCode.startsWith("VIP")) total = total * 0.8;
            else if (voucherCode.startsWith("FREESHIP")) total = total - 30000;
        }
        
        if (paymentMethod.equals("MOMO")) {
            System.out.println("Connecting to Momo API..."); 
        } else if (paymentMethod.equals("VNPAY")) {
            System.out.println("Connecting to VNPay API..."); 
        } else {
            throw new RuntimeException("Payment not supported");
        }
        
        System.out.println("Sending email to " + user.getEmail() + " about order details...");
        return new Order(user, total, "SUCCESS");
    }
}
Lỗi:Hàm checkout vẫn đang trực tiếp điều phối luồng chạy(gọi tuần tự tính tiền -> áp voucher -> thanh toán -> thông báo)
Prompt 2:Dựa vào đoạn code OrderService ở trên bạn hãy tái cấu trúc lại lần nữa để đảm bảo mã nguồn mới khi thêm một loại voucher mới,thêm một Payment Method mới,hoặc thay đổi hình thức thông báo (từ Email sang SMS) sẽ không cần chạm vào hay sửa đổi hàm tính toán cốt lõi
Phần 2:
Prompt 1:Bạn là một chuyên gia về Web Service
Đoạn code dưới đây:
package com.rikkei.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

@Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
            
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
           
            String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
                    
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Logic set Authentication vào SecurityContext (đã rút gọn)
            }
        }
        
        filterChain.doFilter(request, response);
    }
} đang báo lỗi io.jsonwebtoken.ExpiredJwtException: JWT expired at 2026-06-17T10:00:00Z. Current time: 2026-06-17T10:05:00Z
   at io.jsonwebtoken.impl.DefaultJwtParser.parse(DefaultJwtParser.java:381)
   at com.rikkei.security.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:45)
   at
org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:119)
   ...
Bạn hãy chỉ ra nguyên nhân gốc rễ trong luồng hoạt động của sercurity đã ngây ra lỗi trên
Prompt 2:Với nguyên nhân gốc rễ được trả ở trên bạn hãy đưa ra giải pháp để bắt lỗi này một cách tập trung,ở tầng cao nhất của ứng dụng,đảm bảo mọi lỗi liên quan đến xác thực đều trả về một format JSON đồng nhất
Prompt 3:Bạn hãy chứng minh bằng cách đưa ra các đoạn code giải pháp và giải thích tại sao không nên chỉ dùng try-catch đơn thuần bên trong filter
Phần 3:
Prompt 1:Bạn là một chuyên viên phân tích hệ thống có kinh nghiệm 10 năm trong nghề
Khách hàng đang muốn:
1.Quản lý người dùng: Có 3 role chính:Khách hàng(Thường và Vip),Tài xế,quản trị viên
2.Nghiệp vụ tính phí giao hàng phức tạp:
-Phí quãng đường:5km đầu tiên là 40000VNĐ.Từ KM thứ 6 trở đi,cộng thêm 5000VNĐ/KM
-Phụ phí trọng lượng:Dưới 10Kg(Miễn phí).Từ 10kg-30kg(Phụ phí 20% trên quãng đường gốc).Trên 30kg(Phụ phí cố định 10000VNĐ)
-Đặc quyền VIP:Khách VIP được miễn 100% phí quãng đường nhưng vẫn phải chịu phụ phí trọng lượng(nếu có)
-Mã giảm giá:Mã khuyễn mãi(ví dụ: FREESHIP50) giảm tối đa 50000VNĐ trên tổng tiền cuối cùng,nhưng không được áp dụng cho hàng cồng kềnh(>30kg).
3,Theo dõi đơn hàng(tracking):Trạng thái đơn hàng phải cập nhập theo thời gian thực trên app của khách hàng
Dựa vào các yêu cầu của khách hàng bạn hãy đề xuất một bộ Tech Stack phù hợp và đưa ra lý do thuyết phục cho khách hàng
-Giải pháp công nghệ:Java 21 kết hợp Spring Boot 3.x,PostgreSQL,Redis,WebSockets,Flutter
-Em đồng ý với đề xuất đó:
+,Chọn Java vì sự bên bỉ chính xác trong tính toán tài chính
+,Chọn PostgreSQL vì sự an toàn dữ liệu
+,chọn Redis & WebSocket để giải quyết bài toán tốc độ cao và trải nghiệm thời gian thực
Prompt 2:Với những yêu cầu của khách hàng bạn hãy bóc tách nghiệp vụ để xác định các thực thể(entities) cốt lõi của Database và các thuộc tính quan trọng
-Các entity:User,Driver_Profile,Voucher,Order,Order_Tracking_History,Driver_Location_Log
Prompt 3:Bạn là một chuyên gia về vẽ sơ đồ bằng định dạng Mermaid và PlantUML dựa vào các entities cốt lõi trên bạn hãy cho tôi đoạn mã để vẽ sơ đồ ERD
Mã vẽ sơ dồ:
@startuml Logistics_ERD

' Định hình giao diện gọn gàng
skinparam linestyle orthopedic
hide circle

entity "User" as user {
* id : UUID [PK]
--
* phone_number : VARCHAR [UK]
email : VARCHAR
* role : ENUM (CUSTOMER, DRIVER, ADMIN)
customer_tier : ENUM (NORMAL, VIP, NULL)
* status : INT
}

entity "Driver_Profile" as driver_profile {
* id : UUID [PK]
--
* user_id : UUID [FK -> User.id]
* license_plate : VARCHAR
* is_active : BOOLEAN
* current_status : ENUM (AVAILABLE, BUSY, OFFLINE)
}

entity "Voucher" as voucher {
* id : UUID [PK]
--
* code : VARCHAR [UK]
* discount_amount : DECIMAL
* max_weight_limit : DECIMAL
* expiry_date : TIMESTAMP
* usage_limit : INT
}

entity "Order" as order {
* id : UUID [PK]
--
* customer_id : UUID [FK -> User.id]
driver_id : UUID [FK -> User.id]
voucher_id : UUID [FK -> Voucher.id]
* distance : DECIMAL
* weight : DECIMAL
* pickup_address : TEXT
* delivery_address : TEXT
* base_distance_fee : DECIMAL
* weight_surcharge : DECIMAL
* voucher_discount : DECIMAL
* total_price : DECIMAL
* status : ENUM (PENDING, ACCEPTED, ...)
}

entity "Order_Tracking_History" as order_tracking {
* id : BIGINT [PK]
--
* order_id : UUID [FK -> Order.id]
* changed_status : ENUM
* updated_at : TIMESTAMP
note : VARCHAR
}

entity "Driver_Location_Log" as location_log {
* id : BIGINT [PK]
--
* order_id : UUID [FK -> Order.id]
* driver_id : UUID [FK -> User.id]
* latitude : DECIMAL(9,6)
* longitude : DECIMAL(9,6)
* recorded_at : TIMESTAMP
}

' Định nghĩa các mối quan hệ (Relationships)
user ||--o| driver_profile : "1-to-0..1 (Là tài xế)"
user ||--o{ order : "1-to-N (Khách đặt đơn)"
user ||--o{ order : "1-to-N (Tài xế nhận đơn)"
voucher ||--o{ order : "0..1-to-N (Áp dụng mã)"
order ||--|{ order_tracking : "1-to-N (Lịch sử trạng thái)"
order ||--o{ location_log : "1-to-N (Tọa độ di chuyển)"

@enduml
Prompt 4:@Tạo hình ảnh Dựa vào đoạn phân tích dưới đây bạn hãy vẽ sơ đồ ERD
1. Thực thể User (Quản lý Người dùng)Thực thể này lưu trữ toàn bộ người dùng hệ thống.
-Để xử lý 3 Roles và đặc quyền VIP, chúng ta sẽ quản lý bằng các thuộc tính phân loại.
-Thuộc tính quan trọng:
+,id (UUID/BigInt - Khóa chính): Mã định danh duy nhất. 
+,phone_number (Varchar): Số điện thoại (dùng làm tài khoản đăng nhập).
+,email (Varchar): Email nhận thông báo/hóa đơn.
+,role (Enum: CUSTOMER, DRIVER, ADMIN): Phân quyền hệ thống.
+,customer_tier (Enum: NORMAL, VIP, NULL): Phân loại khách hàng (Nếu role là CUSTOMER).
+,status (Int): Trạng thái tài khoản (1: Hoạt động, 0: Bị khóa).
2. Thực thể Driver_Profile (Thông tin tài xế mở rộng)
-Tách riêng thông tin tài xế giúp việc quản lý trạng thái bật/tắt app nhận đơn và định vị không làm ảnh hưởng đến bảng User chung.Thuộc tính quan trọng:id (UUID - Khóa chính)user_id (UUID - Khóa ngoại liên kết bảng User)license_plate (Varchar): Biển số xe.is_active (Boolean): Tài xế có đang bật app sẵn sàng nhận đơn hay không.current_status (Enum: AVAILABLE, BUSY, OFFLINE): Trạng thái xử lý đơn.3. Thực thể Voucher (Quản lý Mã giảm giá)Để phục vụ nghiệp vụ kiểm tra điều kiện áp dụng (Ví dụ: Không áp dụng cho hàng cồng kềnh > 30kg).Thuộc tính quan trọng:id (UUID - Khóa chính)code (Varchar - Duy nhất): Ví dụ FREESHIP50.discount_amount (Decimal): Số tiền giảm (Ví dụ: 50,000 VNĐ).max_weight_limit (Decimal): Giới hạn trọng lượng tối đa được áp dụng (Cấu hình là 30.00 kg).expiry_date (Timestamp): Ngày hết hạn.usage_limit (Int): Số lần sử dụng tối đa.4. Thực thể Order (Quản lý Đơn hàng - Trung tâm hệ thống)Đây là bảng quan trọng nhất, lưu trữ toàn bộ kết quả tính phí chi tiết để làm đối soát tài chính, kế toán sau này. Không được chỉ lưu mỗi "Tổng tiền" cuối cùng, mà phải bóc tách từng loại phí.Thuộc tính quan trọng:id (UUID - Khóa chính)customer_id (UUID - Khóa ngoại link tới bảng User vai Khách hàng)driver_id (UUID - Khóa ngoại link tới bảng User vai Tài xế, có thể null khi mới tạo đơn)voucher_id (UUID - Khóa ngoại, có thể null)Thông tin vận chuyển:distance (Decimal): Quãng đường tính toán được (Ví dụ: 8.5 km).weight (Decimal): Trọng lượng hàng hóa (Ví dụ: 15.0 kg).pickup_address / delivery_address (Text): Địa chỉ chữ.Chi tiết dòng tiền (Pricing Breakdown):base_distance_fee (Decimal): Phí quãng đường gốc (Trước khi miễn giảm VIP).weight_surcharge (Decimal): Phụ phí trọng lượng tính được.voucher_discount (Decimal): Số tiền được giảm từ voucher.total_price (Decimal): Tổng tiền cuối cùng khách phải trả ($Total = Base\_Distance\_Fee + Weight\_Surcharge - Voucher\_Discount$).Trạng thái cốt lõi:status (Enum: PENDING, ACCEPTED, PICKING_UP, DELIVERING, COMPLETED, CANCELLED): Trạng thái đơn hàng.5. Thực thể Order_Tracking_History (Lịch sử trạng thái đơn hàng)Phục vụ hiển thị dòng thời gian (Timeline) trên app của khách hàng (Ví dụ: 08:00 Đã đặt đơn -> 08:05 Tài xế đã nhận).Thuộc tính quan trọng:id (BigInt - Khóa chính)order_id (UUID - Khóa ngoại)changed_status (Enum giống status của Order): Trạng thái chuyển đổi.updated_at (Timestamp): Thời gian ghi nhận.note (Varchar): Ghi chú bổ sung (Ví dụ: "Tài xế đã lấy hàng thành công").6. Thực thể Driver_Location_Log (Lịch sử tọa độ Real-time)Dữ liệu này sẽ được Redis quản lý khi chạy trực ca, nhưng định kỳ hoặc khi kết thúc đơn hàng cần lưu lại một phần vào Database chính để phục vụ việc xem lại bản đồ quãng đường đã đi (Replay Route).Thuộc tính quan trọng:id (BigInt - Khóa chính)order_id (UUID - Khóa ngoại)driver_id (UUID - Khóa ngoại)latitude (Decimal 9,6): Vĩ độ.longitude (Decimal 9,6): Kinh độ.recorded_at (Timestamp): Thời điểm ghi nhận tọa độ.