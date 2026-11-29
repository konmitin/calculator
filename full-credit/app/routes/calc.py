from fastapi import APIRouter

from app.dto.scoring_data import ScoringDataDto
from app.dto.credit_dto import CreditDto

from app.services.calc_credit import CalcCreditService

from fastapi.responses import JSONResponse

import logging

router = APIRouter(prefix="/calculator", tags=["calc"])

@router.post("/calc", response_model=CreditDto)
def get_offers(scoring_data: ScoringDataDto) -> CreditDto:
    
    logging.info('Input data for full loan calculation')
    logging.info(scoring_data)
    
    try:
        calc_credit_service = CalcCreditService(scoring_data)
        
        credit_dto = calc_credit_service.calculating_credit()
                
        return credit_dto
    except ValueError as e:
        logging.error(e)
        
        return JSONResponse(
            status_code=405,          
            content={"error": f"{e}"}
        )