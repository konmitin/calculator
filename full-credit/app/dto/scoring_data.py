from pydantic import BaseModel, Field, field_validator
from app.validation.birth_date import BirthDate

import javaproperties

with open('./app/properties.properties', 'r', encoding='latin-1') as fp:
    props = javaproperties.load(fp)

class ScoringDataDto(BaseModel):
    amount: float = Field(...)
    term: int = Field(...) # month
    firstName: str = Field(...)
    lastName: str = Field(...)
    middleName: str = Field(..., repr=False)
    birth_date: BirthDate = Field(...)
    passportSeries: str = Field(..., pattern=r"^\d{4}$", repr=False)
    passportNumber: str = Field(..., pattern=r"^\d{6}$", repr=False)
    isInsuranceEnabled: bool = Field(...)
    isSalaryClient: bool = Field(...)
    
    @field_validator('amount')
    def amount_positive(cls, v: float) -> float:
        if v <= 0:
            raise ValueError("Amount must be positive and cannot be 0")
        
        if(v < float(props["min_amount"])):
            raise ValueError(f"Minimum loan amount {props["min_amount"]}")
        
        return v
    
    @field_validator('term')
    def term_positive(cls, v: int) -> int:
        if v <= 0:
            raise ValueError("Term must be positive and cannot be 0")
        
        if(v < float(props["min_term"])):
            raise ValueError(f"Minimum loan term {props["min_term"]} (months)")
        
        return v
    
    @field_validator('passportSeries')
    def passport_series_not_space(cls, v: str) -> str:
        v = v.strip().replace(" ", "")
        
        if len(v) < 4:
            raise ValueError("Passport series incorrect")
        
        return v
    
    @field_validator('passportNumber')
    def passport_number_not_space(cls, v: str) -> str:
        v = v.strip().replace(" ", "")
        
        if len(v) < 6:
            raise ValueError("Passport number incorrect")
        
        return v
    
    