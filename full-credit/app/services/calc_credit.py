from app.dto.scoring_data import ScoringDataDto
from app.dto.credit_dto import CreditDto
from app.dto.payment_schedule_element import PaymentScheduleElementDto
from app.services.service import Service

import calendar
from datetime import date
from dateutil.relativedelta import relativedelta

import numpy_financial as npf

import javaproperties
import logging

class CalcCreditService(Service): 
    scoring_data: ScoringDataDto
    
    def __init__(self, scoring_data, props=None, today: date | None = None):
        self.scoring_data = scoring_data
        self.props = props or self.load_props()
        self.today = today or date.today()
    
    def calculating_credit(self) -> CreditDto:
        credit_dto = CreditDto(
            amount=self.scoring_data.amount,
            term=self.scoring_data.term,
            isInsuranceEnabled=self.scoring_data.isInsuranceEnabled, 
            isSalaryClient=self.scoring_data.isSalaryClient
        )
        
        self.calculating_credit_total_amount(credit_dto)
        
        logging.info('Calculation of the monthly payment and interest rate')
        logging.info(credit_dto)
                
        self.calculating_credit_schedule_payments(credit_dto)
        
        logging.info('Full loan calculation')
        logging.info(credit_dto)
        
        return credit_dto
    
    
    def calculating_credit_total_amount(self, credit_dto: CreditDto):
        print(self.props)
        credit_dto.rate = float(self.props["base_rate"])
                             
        if(credit_dto.isInsuranceEnabled):
            credit_dto.rate -= int(self.props["insurance_rate"])
            credit_dto.amount += int(self.props["insurance_price"])
            
        if(credit_dto.isSalaryClient):
            credit_dto.rate -= int(self.props["salary_rate"])
            
        monthlyRate = credit_dto.rate / 100 / 12
        credit_dto.monthlyPayment = round((credit_dto.amount * monthlyRate * (1 + monthlyRate) ** credit_dto.term) / ((1 + monthlyRate) ** credit_dto.term - 1), 2)
        
        return credit_dto
    
    def calculating_credit_schedule_payments(self, credit_dto: CreditDto):
        today = self.today
        prev_month = today
        
        remaining  = credit_dto.amount
        
        toIrr = [-credit_dto.amount]
            
        monthlyRate = credit_dto.rate / 100
        totalPayment = credit_dto.monthlyPayment
        
        for i in range(1, credit_dto.term + 1):
            current_month = today + relativedelta(months=i)
            
            periodK = (current_month - prev_month).days / (366 if calendar.isleap(current_month.year) else 365)
            
            if(i==credit_dto.term):                           
                interest = round(remaining * monthlyRate * periodK, 2)
                principal  = remaining
                
                totalPayment = principal + interest
                
                remaining = 0
            else:
                interest = round(remaining * monthlyRate * periodK, 2)
                principal  =  round(totalPayment - interest, 2)
                
                remaining  -= round(principal, 2)
                
                
            payment = PaymentScheduleElementDto(
                number=i,
                date=current_month,
                totalPayment=totalPayment,
                interestPayment=interest,
                debtPayment = principal,
                remainingDebt = remaining
            )
            
            toIrr += [totalPayment]
            
            credit_dto.paymentSchedule.append(payment)
            
            prev_month = current_month
        
        credit_dto.psk = round((npf.irr(toIrr) or 0) * 12 * 100, 3)
        
        return credit_dto
            