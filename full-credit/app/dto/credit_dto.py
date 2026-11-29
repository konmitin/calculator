from pydantic import BaseModel, Field, field_validator
from app.dto.payment_schedule_element import PaymentScheduleElementDto

class CreditDto(BaseModel):
    amount: float = 0
    term: int = 0
    monthlyPayment: float = 0
    rate: float = 0
    psk: float = 0
    isInsuranceEnabled: bool = False
    isSalaryClient: bool = False
    paymentSchedule: list[PaymentScheduleElementDto] = []