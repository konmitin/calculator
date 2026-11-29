from typing import Annotated
from pydantic import AfterValidator

from datetime import date
from dateutil.relativedelta import relativedelta


def birth_date_validate(v: date) -> date:
    current = date.today()
    diff = relativedelta(current, v)
    
    if(diff.years < 18 or diff.years > 70):
        raise ValueError("The borrower's age must be 18 or older, but not over 70 years")

    return v

BirthDate = Annotated[date, AfterValidator(birth_date_validate)]
