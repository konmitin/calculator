from fastapi import FastAPI
from app.routes import offers
from app.routes import calc

import logging

logging.basicConfig(
    filename='app/logs/app.log', 
    level=logging.DEBUG,
    format='%(asctime)s - %(levelname)s - %(message)s'
)

app = FastAPI()

app.include_router(offers.router)
app.include_router(calc.router)

 