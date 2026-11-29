from pydantic import BaseModel, Field, field_validator, EmailStr
from datetime import date

class LoanStatementRequestDto(BaseModel):
    amount: float = Field(...) # сумма кредита
    term: int = Field(...) # month
    first_name: str = Field(...)
    middle_name: str = Field(...)
    email: EmailStr = Field(...)
    birth_date: date = Field(...)
    passport_series: str = Field(..., pattern=r"^\d{4}$")
    passport_number: str = Field(..., pattern=r"^\d{6}$")
    
    @field_validator('amount')
    def amount_positive(cls, v: float) -> float:
        if v <= 0:
            raise ValueError("Amount must be positive and cannot be 0")
        
        return v
    
    @field_validator('term')
    def term_positive(cls, v: int) -> int:
        if v <= 0:
            raise ValueError("Term must be positive and cannot be 0")
        
        return v
    
    @field_validator('passport_series')
    def passport_series_not_space(cls, v: str) -> str:
        v = v.strip().replace(" ", "")
        
        if len(v) < 4:
            raise ValueError("Passport series incorrect")
        
        return v
    
    @field_validator('passport_number')
    def passport_number_not_space(cls, v: str) -> str:
        v = v.strip().replace(" ", "")
        
        if len(v) < 6:
            raise ValueError("Passport number incorrect")
        
        return v
    
    