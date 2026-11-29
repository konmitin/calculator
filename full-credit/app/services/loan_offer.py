from app.dto.loan_statement_request import LoanStatementRequestDto
from app.dto.loan_offer import LoanOfferDto
import uuid
import javaproperties
from datetime import date

with open('./app/properties.properties', 'r', encoding='latin-1') as fp:
    props = javaproperties.load(fp)

class LoanOfferService:
    loanOffers: list = list()
    lastError: str = ""
    
    def calculation_offers(self, offers: list[LoanOfferDto]):
        
        for offer in offers:
            offer.rate = int(props["base_rate"])
             
            if(offer.isInsuranceEnabled):
                offer.rate -= int(props["insurance_rate"])
                offer.totalAmount += int(props["insurance_price"])
                
            if(offer.isSalaryClient):
                offer.rate -= int(props["salary_rate"])
                
            offer.totalAmount += offer.requestedAmount + (offer.requestedAmount * (offer.rate / 100)) * (offer.term / 12)
            offer.monthlyPayment = round(offer.totalAmount / offer.term, 2)
            
        return offers
        
    
    def create_loan_offers(self, LoanStatementRequest: LoanStatementRequestDto) -> list[LoanOfferDto]:
        statementId=str(uuid.uuid4())
        requestedAmount = LoanStatementRequest.amount
        
        if(requestedAmount < float(props["min_amount"])):
            raise ValueError(f"Минимальный размер кредита {props["min_amount"]}")
        
    
        term = LoanStatementRequest.term
        
        if(term < float(props["min_term"])):
            raise ValueError(f"Минимальный срок кредита {props["min_term"]} (месяц)")
        
        currentYear = date.today().year
        
        if(currentYear - LoanStatementRequest.birth_date.year < 18 | currentYear - LoanStatementRequest.birth_date.year > 70):
            raise ValueError("Возраст заемщика должен быть 18 и более, но не старше 70 лет")
        
        loanOffer1 = LoanOfferDto(
            statementId=statementId,       
            isInsuranceEnabled = False, 
            isSalaryClient = False,
            requestedAmount=requestedAmount,
            term=term
        )
        self.loanOffers.append(loanOffer1)
        
        loanOffer3 = LoanOfferDto(
            statementId=statementId, 
            isInsuranceEnabled = False, 
            isSalaryClient = True,
            requestedAmount=requestedAmount,
            term=term
        )
        self.loanOffers.append(loanOffer3)
        
        loanOffer2 = LoanOfferDto(
            statementId=statementId, 
            isInsuranceEnabled = True, 
            isSalaryClient = False,
            requestedAmount=requestedAmount,
            term=term
        )
        self.loanOffers.append(loanOffer2)
        
        loanOffer4 = LoanOfferDto(
            statementId=statementId, 
            isInsuranceEnabled = True, 
            isSalaryClient = True,
            requestedAmount=requestedAmount,
            term=term
        )
        self.loanOffers.append(loanOffer4)  
        
        self.loanOffers = self.calculation_offers(self.loanOffers)
            
        return sorted(self.loanOffers, key=lambda offer: offer.rate)
    
    

