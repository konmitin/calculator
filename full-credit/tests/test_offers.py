import pytest
from pydantic import ValidationError
from fastapi import FastAPI
from fastapi.testclient import TestClient

from app.routes.offers import router
from app.dto.loan_statement_request import LoanStatementRequestDto
from app.dto.loan_offer import LoanOfferDto
from app.services.loan_offer import LoanOfferService


@pytest.fixture
def service():
    return LoanOfferService()


@pytest.fixture
def client(service):
    app = FastAPI()
    app.include_router(router)
    app.dependency_overrides[LoanOfferService] = lambda: service
    yield TestClient(app)
    app.dependency_overrides.clear()

@pytest.fixture
def request_dto():
    return LoanStatementRequestDto(
        amount=100000,
        term=24,
        firstName="Ivan",
        middleName="Ivanovich",
        email="ivan@example.com",
        birth_date="1990-01-01",
        passportSeries="1234",
        passportNumber="123456",
    )
    
def test_creates_four_offers_with_all_combinations(service, request_dto):
    offers = service.create_loan_offers(request_dto)

    assert len(offers) == 4
    combos = {(o.isInsuranceEnabled, o.isSalaryClient) for o in offers}
    assert combos == {(False, False), (False, True), (True, False), (True, True)}
    
def test_offers_sorted_by_rate(service, request_dto):
    offers = service.create_loan_offers(request_dto)
    rates = [o.rate for o in offers]
    assert rates == sorted(rates)
    
@pytest.mark.parametrize("field, value, msg", [
    ("amount", 0,    "amount"),
    ("amount", -100, "amount"),
    ("term",   0,    "term"),
    ("term",   -1,   "term"),
    ("email",   "iv@jkf",   "term"),
])
def test_get_offers_validation_errors(client, request_dto, field, value, msg):
    payload = request_dto.model_copy(update={field: value})
    response = client.post("/calculator/offers", json=payload.model_dump_json())
    assert response.status_code == 422
        
