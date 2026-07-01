Bước 1 — Khởi tạo dự án
Đọc file SRS đính kèm (Hotel & Resort Management System). Dựa vào đó, khởi tạo cấu trúc dự án Spring Boot 3 (Java 17) với Maven, gồm pom.xml đầy đủ dependencies: Web, Data JPA, Security, Validation, MySQL connector, JWT (jjwt), Swagger (springdoc-openapi), Lombok, MapStruct, JUnit5/Mockito. Tạo class Application chính. Tạo cấu trúc thư mục package theo kiến trúc layered: config, security, entity, repository, dto/request, dto/response, service, service/impl, controller, exception, scheduler.
Bước 2 — Entity Layer
Dựa vào ERD trong SRS (mục 9) và các module (User, Room, Booking, Payment, Service), tạo toàn bộ JPA entity: BaseEntity (id, createdAt, updatedAt với auditing), User, Role (enum), Room, RoomType/RoomStatus (enum), HotelService, Booking, BookingStatus (enum), BookingServiceItem, Payment, PaymentMethod/PaymentStatus (enum). Thiết lập đúng quan hệ OneToMany/ManyToOne/OneToOne.
Bước 3 — Exception Handling
Tạo các custom exception: ResourceNotFoundException, BadRequestException, ConflictException, UnauthorizedException. Tạo GlobalExceptionHandler dùng @RestControllerAdvice xử lý tất cả exception trên cùng lỗi validation, trả về response thống nhất dạng ApiResponse<T> (success, message, data, timestamp).
Bước 4 — DTO Layer
Tạo DTO request (RegisterRequest, LoginRequest, RoomRequest, BookingRequest, ServiceItemRequest, PaymentRequest, HotelServiceRequest, UpdateUserRequest) có validation Jakarta Bean Validation đầy đủ (@NotBlank, @Email, @Future...). Tạo DTO response tương ứng (UserResponse, RoomResponse, BookingResponse, PaymentResponse, JwtResponse, RevenueReportResponse...).
Bước 5 — Repository Layer
Tạo Spring Data JPA repository cho từng entity. Với BookingRepository, viết thêm query kiểm tra booking trùng lịch (hasOverlappingBooking) và query lấy booking PENDING quá hạn. Với RoomRepository, viết query tìm phòng còn trống theo khoảng ngày (loại trừ phòng đã có booking active và phòng đang MAINTENANCE).
Bước 6 — Security & JWT
Triển khai xác thực JWT hoàn chỉnh: UserPrincipal, CustomUserDetailsService, JwtTokenProvider (generate/validate token), JwtAuthenticationFilter, JwtAuthenticationEntryPoint. Tạo SecurityConfig cấu hình SecurityFilterChain: stateless session, phân quyền endpoint theo 3 role CUSTOMER/RECEPTIONIST/ADMIN đúng theo Actors trong SRS mục 2. Thêm CorsConfig và SwaggerConfig (bearer auth scheme).
Bước 7 — Service Layer (Interface)
Tạo interface cho từng service: AuthService, UserService, RoomService, BookingService, PaymentService, HotelServiceManagementService, ReportService, khai báo đầy đủ method theo Functional Requirements FR1-FR6 trong SRS.
Bước 8 — Service Layer (Implementation) — Auth & User
Triển khai AuthServiceImpl (register mã hoá password bằng BCrypt, login sinh JWT) và UserServiceImpl (CRUD, đổi role, deactivate). Xử lý conflict khi email/phone đã tồn tại.
Bước 9 — Service Layer — Room
Triển khai RoomServiceImpl: CRUD phòng, kiểm tra trùng số phòng, tìm phòng trống theo ngày, đổi trạng thái phòng.
Bước 10 — Service Layer — Booking (quan trọng nhất)
Triển khai BookingServiceImpl áp dụng đúng Business Rules trong SRS mục 6: (1) một phòng chỉ có một booking active tại một thời điểm — kiểm tra overlap trước khi tạo; (2) check-out phải sau check-in; (3) không đặt phòng đang Occupied/Maintenance; (4) tính tổng tiền gồm giá phòng + dịch vụ kèm theo. Viết đầy đủ luồng chuyển trạng thái: PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT, và CANCELLED. Khi check-in đổi phòng thành OCCUPIED, check-out đổi thành CLEANING.
Bước 11 — Service Layer — Payment & Service quản lý
Triển khai PaymentServiceImpl (xử lý thanh toán, sinh transactionRef, tự động confirm booking sau khi thanh toán, hỗ trợ refund) và HotelServiceManagementServiceImpl (CRUD dịch vụ kèm theo như spa, ăn sáng, giặt ủi).
Bước 12 — Report Service
Triển khai ReportServiceImpl tính báo cáo doanh thu theo khoảng ngày (mục FR6): tổng doanh thu, tổng booking, tổng check-in, tổng hủy, tỷ lệ lấp đầy phòng (occupancy rate), và breakdown doanh thu theo từng ngày.
Bước 13 — Scheduler
Tạo BookingAutoCancelScheduler dùng @Scheduled chạy định kỳ (mỗi 15 phút) để tự động hủy các booking PENDING quá 24 giờ, đúng business rule trong SRS.
Bước 14 — Controller Layer
Tạo REST controller cho từng module theo danh sách API trong SRS mục 10 (/api/auth, /api/users, /api/rooms, /api/bookings, /api/payments, /api/services, /api/reports). Áp dụng @Valid cho request body, response luôn bọc trong ApiResponse, gắn Swagger annotation (@Tag, @Operation).
Bước 15 — Cấu hình application.yml
Viết application.yml cấu hình datasource MySQL (dùng biến môi trường), JPA (ddl-auto update, dialect MySQL), JWT secret/expiration, Swagger path, actuator health endpoint.
Bước 16 — Unit Test
Viết unClaude's response was interrupted.tôi cần bạn viết promt chuyên nghiệp hơn của một lập trình viên có 20 năm kinh nghiệm sử dụng ai và promt cho srs nữaOrchestrated tiered prompts cho SRS và system development từ senior engineer perspectiveOrchestrated tiered prompts cho SRS và system development từ senior engineer perspectiveDưới đây là bộ prompt được viết theo phong cách một Senior Engineer / Solution Architect 20 năm kinh nghiệm làm việc với AI — có ngữ cảnh, ràng buộc kỹ thuật, tiêu chí nghiệm thu (acceptance criteria) rõ ràng thay vì yêu cầu chung chung.

PHẦN 0 — Prompt tạo/tinh chỉnh tài liệu SRS
Bạn là một Business Analyst / Solution Architect có 15+ năm kinh nghiệm viết SRS cho hệ thống doanh nghiệp theo chuẩn IEEE 830.

Nhiệm vụ: Viết một tài liệu Software Requirements Specification (SRS) hoàn chỉnh cho hệ thống "Hotel & Resort Management System" với các yêu cầu sau:

BỐI CẢNH:
- Hệ thống backend RESTful API cho khách sạn/resort quy mô vừa (50-200 phòng)
- 3 nhóm actor: Customer, Receptionist, Administrator
- Phải hỗ trợ đa chi nhánh trong tương lai (thiết kế mở rộng được)

YÊU CẦU NỘI DUNG (bắt buộc đủ các mục):
1. Giới thiệu: mục đích, phạm vi, đối tượng đọc, định nghĩa thuật ngữ
2. Actors & Use Cases: mô tả chi tiết quyền hạn từng actor, kèm sơ đồ use case dạng Mermaid
3. Functional Requirements: đánh số FR1...FRn, mỗi FR có mô tả, input, output, exception flow
4. Non-functional Requirements: hiệu năng (SLA cụ thể theo số), bảo mật, khả năng mở rộng, khả năng chịu lỗi
5. Business Rules: liệt kê dạng "IF...THEN", đánh số BR1...BRn, không mơ hồ
6. Data Model: ERD dạng Mermaid + mô tả từng entity, kiểu dữ liệu, ràng buộc (constraint)
7. API Contract: liệt kê endpoint, method, request/response schema mẫu (JSON)
8. Kiến trúc kỹ thuật đề xuất: layered architecture, tech stack, lý do lựa chọn
9. Acceptance Criteria: tiêu chí nghiệm thu cho từng module

RÀNG BUỘC CHẤT LƯỢNG:
- Mỗi Business Rule phải đủ cụ thể để lập trình viên implement mà không cần hỏi lại (ví dụ không viết "hệ thống phải nhanh" mà viết "response time < 2s với p95, < 5s với p99 khi tải 500 concurrent user")
- Không được có yêu cầu mâu thuẫn nhau giữa các mục
- Đánh số tất cả requirement để traceability
- Xuất ra file Word (.docx) có mục lục, heading, table đúng chuẩn

Nếu có tài liệu SRS cũ đính kèm, hãy dùng nó làm baseline, chỉ ra các thiếu sót/mơ hồ so với checklist trên và bổ sung, không viết lại từ đầu.

PHẦN 1 — Master Prompt / Project Brief (đưa cho AI trước khi bắt đầu code)
Vai trò: Bạn là Senior Backend Engineer 10+ năm kinh nghiệm với Spring Boot/Java, chuyên viết production-grade code. Tôi sẽ làm việc với bạn qua nhiều phiên, mỗi phiên implement một module. Hãy tuân thủ nghiêm ngặt các nguyên tắc sau xuyên suốt toàn bộ dự án:

TECH STACK CỐ ĐỊNH:
- Java 17, Spring Boot 3.2.x, Spring Security 6 (JWT stateless), Spring Data JPA/Hibernate
- MySQL 8 (production), H2 (test)
- Lombok, MapStruct cho mapping, Bean Validation (Jakarta)
- springdoc-openapi cho Swagger, JUnit5 + Mockito + AssertJ cho test
- Maven, Docker/docker-compose

NGUYÊN TẮC KIẾN TRÚC:
- Layered architecture nghiêm ngặt: Controller chỉ gọi Service, không truy cập Repository trực tiếp. Service chứa business logic, Repository chỉ query.
- DTO tách biệt hoàn toàn khỏi Entity, không bao giờ trả Entity ra ngoài Controller.
- Toàn bộ business rule (từ SRS mục 6) phải nằm ở Service layer, có comment trích dẫn rule number, và có unit test tương ứng — không rule nào được viết mà thiếu test.
- Exception xử lý tập trung qua @RestControllerAdvice, không try-catch rải rác trong Controller.
- Transaction boundary rõ ràng: @Transactional(readOnly=true) mặc định ở Service, chỉ @Transactional cho method có ghi dữ liệu.
- Không hardcode bất kỳ config nào (secret, port, db credential) — dùng application.yml + biến môi trường.

CHUẨN CODE:
- Tuân thủ Google Java Style Guide
- Method không quá 40 dòng, class không quá 300 dòng — nếu vượt, đề xuất tách nhỏ
- Naming rõ ràng, không viết tắt tùy tiện
- Mọi API endpoint phải có Swagger annotation đầy đủ (@Operation, @ApiResponse)
- Mọi input từ client phải validate ở tầng DTO trước khi vào Service

QUY TRÌNH LÀM VIỆC:
- Trước khi viết code cho một module, hãy tóm tắt lại: (a) bạn hiểu yêu cầu module đó thế nào, (b) các edge case bạn sẽ xử lý, (c) các quyết định thiết kế cần tôi xác nhận. Chỉ code sau khi tôi confirm.
- Sau khi code xong một module, liệt kê rõ: các business rule đã implement (kèm số rule), các edge case đã cover trong test, các giả định (assumption) bạn đã tự đưa ra.
- Nếu SRS có điểm mơ hồ hoặc thiếu, dừng lại hỏi tôi thay vì tự suy diễn.

Xác nhận bạn đã hiểu các nguyên tắc trên trước khi tôi giao module đầu tiên.

PHẦN 2 — Prompt theo từng module (chuẩn senior)
Module: Entity & Data Model
Dựa trên ERD và data model trong SRS (mục 9), thiết kế JPA entity layer với các yêu cầu sau:

- Áp dụng BaseEntity (id, createdAt, updatedAt) dùng @MappedSuperclass + JPA Auditing, không lặp code ở từng entity
- Chọn FetchType hợp lý cho từng quan hệ (giải thích lý do LAZY vs EAGER cho từng association), tránh N+1 query
- Đặt index rõ ràng cho các cột dùng để query thường xuyên (email, roomNumber, status, ngày check-in/out)
- Ràng buộc unique/not-null phải khớp 100% với Business Rules trong SRS
- Dùng enum cho các trường trạng thái (Status), không dùng String/int magic value
- Với quan hệ OneToMany có cascade, phải cân nhắc và giải thích rõ orphanRemoval

Sau khi tạo xong, liệt kê bảng ánh xạ: [SRS Business Rule] → [Ràng buộc entity tương ứng], để tôi review có bỏ sót gì không.
Module: Business Logic — Booking
Đây là module lõi, cần độ chính xác cao nhất. Implement BookingService với yêu cầu:

1. Trước khi code, liệt kê toàn bộ edge case liên quan đến đặt phòng mà bạn nghĩ ra, kể cả những case KHÔNG được nêu tường minh trong SRS (ví dụ: race condition khi 2 khách đặt cùng phòng cùng lúc, timezone khi so sánh ngày, booking qua nửa đêm, huỷ booking đã thanh toán...). Hỏi tôi cách xử lý cho từng case chưa rõ trước khi code.

2. Với race condition đặt trùng phòng: đề xuất giải pháp (pessimistic lock / optimistic lock với version / unique constraint ở DB level) kèm ưu nhược điểm, để tôi chọn.

3. Viết business logic với transaction isolation phù hợp, đảm bảo tính nhất quán dữ liệu ngay cả dưới tải đồng thời.

4. Viết test không chỉ cho happy path mà bắt buộc có: concurrent booking test (2 thread đặt cùng phòng cùng thời điểm), boundary date test (check-in = check-out, đặt sát nửa đêm), test rollback khi lỗi giữa chừng khi có service kèm theo.

5. Output cuối: bảng traceability Business Rule (SRS mục 6) → method implement → test case verify.
   Module: Security/JWT
   Implement authentication/authorization layer với các yêu cầu bảo mật production-grade:

- JWT secret tối thiểu 256-bit, không hardcode, đọc từ biến môi trường, fail-fast nếu thiếu khi khởi động
- Access token có thời hạn ngắn (giải thích trade-off nếu tôi cần thêm refresh token — hỏi tôi có cần refresh token flow không trước khi quyết định không làm)
- Password: BCrypt với cost factor tối thiểu 10, validate độ mạnh password ở tầng DTO
- Chống brute-force: đề xuất rate limiting cho endpoint /login (hỏi tôi có muốn thêm Bucket4j/Redis không, hay để version sau)
- Method-level security (@PreAuthorize) cho các action nhạy cảm thay vì chỉ dựa vào URL pattern, vì URL pattern dễ bị bypass khi thêm endpoint mới mà quên cấu hình
- Không log token hoặc password dưới bất kỳ hình thức nào kể cả ở mức DEBUG

Sau khi code xong, liệt kê các lỗ hổng bảo mật OWASP Top 10 liên quan đến auth mà bạn đã chủ động phòng chống, và lỗ hổng nào còn tồn tại cần tôi biết (ví dụ: chưa có account lockout, chưa có 2FA...).
Module: Testing & QA
Viết test suite cho toàn bộ service layer đã implement với chiến lược:

- Unit test (Mockito): cô lập hoàn toàn dependency, tập trung vào business logic và edge case
- Integration test (Spring Boot Test + H2 hoặc Testcontainers): verify luồng end-to-end qua nhiều layer thật
- Coverage tối thiểu 80% cho service layer, ưu tiên chất lượng test case hơn số lượng — không viết test chỉ để tăng coverage mà không assert gì có ý nghĩa
- Với mỗi Business Rule trong SRS, phải có ít nhất 1 test case chứng minh rule được tuân thủ VÀ 1 test case chứng minh vi phạm rule bị chặn đúng cách (negative test)
- Đặt tên test theo pattern: methodName_condition_expectedResult, dùng @DisplayName tiếng Việt mô tả rõ ngữ cảnh nghiệp vụ

Xuất báo cáo: bảng liệt kê Business Rule → test case cover → có pass hay chưa.
Module: Code Review / Refactor (dùng sau khi có code)
Đóng vai Tech Lead thực hiện code review nghiêm khắc cho toàn bộ codebase đính kèm. Kiểm tra theo checklist:

1. Vi phạm nguyên tắc SOLID ở đâu, đề xuất refactor cụ thể
2. Các chỗ có nguy cơ N+1 query, thiếu index, hoặc transaction scope sai
3. Các chỗ business rule bị code ở sai layer (ví dụ logic nghiệp vụ lọt vào Controller)
4. Các lỗ hổng bảo mật: thiếu validate input, thiếu authorization check, thông tin nhạy cảm lộ trong response/log
5. Exception handling có bị nuốt lỗi (swallow exception) ở đâu không
6. Naming, code duplication, magic number chưa được extract thành constant

Output dạng bảng: [File:Line] | [Vấn đề] | [Mức độ nghiêm trọng: Critical/Major/Minor] | [Đề xuất fix]. Không sửa code ngay, chỉ liệt kê để tôi duyệt trước.
