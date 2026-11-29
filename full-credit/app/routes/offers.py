from fastapi import APIRouter, HTTPException
from app.dto.loan_statement_request import LoanStatementRequestDto
from app.dto.loan_offer import LoanOfferDto
from app.services.loan_offer import LoanOfferService
from fastapi.responses import JSONResponse
import logging

router = APIRouter(prefix="/calculator", tags=["offers"])

@router.post("/offers", response_model=list[LoanOfferDto])
def get_offers(LoanStatementRequest: LoanStatementRequestDto) -> list[LoanOfferDto]:
    
    try:
        logging.info("Input data for calculating loan offers")
        logging.info(LoanStatementRequest)
            
        loanOfferService = LoanOfferService()
        loanOffers = loanOfferService.create_loan_offers(LoanStatementRequest)
        
        
    except ValueError as e:
        logging.error("Failed to create offers: %s", e)
        
        return HTTPException(
            status_code=400,          
            content={"error": f"{e}"}
        )
        
    logging.info("Sorted list of offers", loanOffers)
    
    return loanOffers