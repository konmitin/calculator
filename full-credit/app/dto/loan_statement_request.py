from pydantic import BaseModel, Field, field_validator, EmailStr
from datetime import date
from dateutil.relativedelta import relativedelta
import javaproperties
import logging

with open('./app/properties.properties', 'r', encoding='latin-1') as fp:
    props = javaproperties.load(fp)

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
        
        if(v < float(props["min_amount"])):
            raise ValueError(f"Minimum loan amount {props["min_amount"]}")
        
        return v
    
    @field_validator('birth_date')
    def birth_date_validate(cls, v: date) -> date:
        current = date.today()
        diff = relativedelta(current, v)
        
        if(diff.years < 18 or diff.years > 70):
            raise ValueError("The borrower's age must be 18 or older, but not over 70 years")
    
        return v
    
    @field_validator('term')
    def term_positive(cls, v: int) -> int:
        if v <= 0:
            raise ValueError("Term must be positive and cannot be 0")
        
        if(v < float(props["min_term"])):
            raise ValueError(f"Minimum loan term {props["min_term"]} (months)")
        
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
    
    