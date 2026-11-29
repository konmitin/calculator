from fastapi import FastAPI
from app.routes import offers

app = FastAPI()

app.include_router(offers.router)

 