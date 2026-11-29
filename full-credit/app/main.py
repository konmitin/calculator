from fastapi import FastAPI
from app.routes import offers
from app.routes import calc

app = FastAPI()

app.include_router(offers.router)
app.include_router(calc.router)

 