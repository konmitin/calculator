from fastapi import APIRouter

from app.dto.scoring_data import ScoringDataDto
from app.dto.credit_dto import CreditDto

from app.services.calc_credit import CalcCreditService

from fastapi.responses import JSONResponse

router = APIRouter(prefix="/calculator", tags=["calc"])

@router.post("/calc", response_model=CreditDto)
def get_offers(scoring_data: ScoringDataDto) -> CreditDto:
    
    credit_dto = {}
    
    try:
        calc_credit_service = CalcCreditService(scoring_data)
        return calc_credit_service.calculating_credit()
    except ValueError as e:
        return JSONResponse(
            status_code=405,          
            content={"error": f"{e}"}
        )
        
    return credit_dto