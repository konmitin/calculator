from fastapi import APIRouter
from app.dto.loan_statement_request import LoanStatementRequestDto
from app.dto.loan_offer import LoanOfferDto
from app.services.loan_offer import LoanOfferService
from fastapi.responses import JSONResponse

router = APIRouter(prefix="/calculator", tags=["offers"])

@router.post("/offers", response_model=list[LoanOfferDto])
def get_offers(LoanStatementRequest: LoanStatementRequestDto) -> list[LoanOfferDto]:
    
    try:
        loanOfferService = LoanOfferService()
        loanOffers = loanOfferService.create_loan_offers(LoanStatementRequest)
    except ValueError as e:
        return JSONResponse(
            status_code=405,          
            content={"error": f"{e}"}
        )
        
    return loanOffers