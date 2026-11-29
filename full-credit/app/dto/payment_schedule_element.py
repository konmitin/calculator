from pydantic import BaseModel, Field, field_validator
from datetime import date

class PaymentScheduleElementDto(BaseModel):
    number: int
    date: date
    totalPayment: float
    interestPayment: float
    debtPayment: float
    remainingDebt: float