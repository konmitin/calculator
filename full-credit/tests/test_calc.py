import math
from datetime import date
from pydantic import ValidationError

import pytest

from app.dto.scoring_data import ScoringDataDto
from app.services.calc_credit import CalcCreditService


PROPS = {
    "base_rate": "15",
    "insurance_rate": "2",
    "salary_rate": "1",
    "insurance_price": "1000",
}


@pytest.fixture
def scoring_data():
    return ScoringDataDto(
        amount=100000,
        term=24,
        firstName="Ivan",
        lastName="Ivanov",
        middleName="Ivanovich",
        birth_date="1990-01-01",
        passportSeries="1234",
        passportNumber="123456",
        isInsuranceEnabled=False,
        isSalaryClient=False,
    )


@pytest.fixture
def service_factory(scoring_data):
    def _make(**overrides):
        data = scoring_data.model_copy(update=overrides) if overrides else scoring_data
        return CalcCreditService(
            data,
            props=PROPS,
            today=date(2024, 1, 15),   # фиксируем дату для детерминизма
        )
    return _make

def test_credit_dto_contains_input_amounts(service_factory):
    dto = service_factory().calculating_credit()

    assert dto.amount == 100000
    assert dto.term == 24
    assert dto.isInsuranceEnabled is False
    assert dto.isSalaryClient is False
    assert dto.rate == 15.0
    
def test_monthly_payment_annuity_formula(service_factory):
    dto = service_factory().calculating_credit()
    r = dto.rate / 100 / 12
    expected = round(dto.amount * r * (1 + r) ** dto.term / ((1 + r) ** dto.term - 1), 2)
    assert dto.monthlyPayment == pytest.approx(expected, abs=0.01)
    
def test_schedule_has_term_payments(service_factory):
    dto = service_factory(term=12).calculating_credit()
    assert len(dto.paymentSchedule) == 12
    assert [p.number for p in dto.paymentSchedule] == list(range(1, 13))
    
def test_remaining_debt_zero_at_end(service_factory):
    dto = service_factory(term=12).calculating_credit()
    assert dto.paymentSchedule[-1].remainingDebt == 0
    
@pytest.mark.parametrize("field, value", [
    ("amount", 0),
    ("amount", -100),
    ("term",   0),
    ("term",   -1),
    ("birth_date",   "2023-07-11"),
])
def test_get_calc_validation_errors(scoring_data, field, value):
    payload = scoring_data.model_dump()
    payload[field] = value

    with pytest.raises(ValidationError) as exc_info:
        ScoringDataDto(**payload)

    errors = exc_info.value.errors()
    assert any(e["loc"] == (field,) for e in errors)