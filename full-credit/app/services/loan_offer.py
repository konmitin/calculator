from app.dto.loan_statement_request import LoanStatementRequestDto
from app.dto.loan_offer import LoanOfferDto

import uuid
import javaproperties
import logging

from datetime import date

with open('./app/properties.properties', 'r', encoding='latin-1') as fp:
    props = javaproperties.load(fp)

class LoanOfferService:    
    def __init__(self):
        self.loanOffers = list()
    
    def calculation_offers(self, offers: list[LoanOfferDto]):
        
        for offer in offers:
            offer.rate = int(props["base_rate"])
            offer.totalAmount += offer.requestedAmount
            
            if(offer.isInsuranceEnabled):
                offer.rate -= int(props["insurance_rate"])
                offer.totalAmount += int(props["insurance_price"])
                
            if(offer.isSalaryClient):
                offer.rate -= int(props["salary_rate"])
                
            
            monthlyRate = offer.rate / 100 / 12
            offer.monthlyPayment = round((offer.totalAmount * monthlyRate * (1 + monthlyRate) ** offer.term) / ((1 + monthlyRate) ** offer.term - 1), 2)
                    
            
        return offers
        
    
    def create_loan_offers(self, LoanStatementRequest: LoanStatementRequestDto) -> list[LoanOfferDto]:
        statementId=str(uuid.uuid4())
        requestedAmount = LoanStatementRequest.amount       
        term = LoanStatementRequest.term
        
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
        
        logging.info("4 offers have been created")
        logging.info(self.loanOffers)
        
        self.loanOffers = self.calculation_offers(self.loanOffers)
        
        logging.info("Offers have been calculated")
        logging.info(self.loanOffers)
            
        return sorted(self.loanOffers, key=lambda offer: offer.rate, reverse=True)
    
    

