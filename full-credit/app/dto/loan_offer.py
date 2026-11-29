from pydantic import BaseModel, Field

class LoanOfferDto(BaseModel):
    statementId: str
    requestedAmount: float = 0
    totalAmount: float = 0
    term: int = 0
    monthlyPayment: float = 0
    rate: float = 0
    isInsuranceEnabled: bool = False
    isSalaryClient: bool = False