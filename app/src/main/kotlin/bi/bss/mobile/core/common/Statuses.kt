package bi.bss.mobile.core.common

enum class RequestStatus { PENDING, UNDER_REVIEW, ADDITIONAL_INFORMATION_REQUIRED, APPROVED, REJECTED }
enum class VerificationStatus { PENDING, UNDER_REVIEW, VERIFIED, REJECTED, SUSPENDED }
enum class PaymentStatus { PENDING, SUCCESS, FAILED, REFUNDED }
enum class ContentStatus { DRAFT, PUBLISHED, EXPIRED, ARCHIVED }
enum class ApplicationStatus { SUBMITTED, UNDER_REVIEW, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN }
enum class SupportStatus { NEW, WAITING, IN_PROGRESS, RESOLVED, CLOSED }

data class NavBadge(val count: Int = 0)
