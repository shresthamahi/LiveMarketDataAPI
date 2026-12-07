
from pydantic import Basemodel

class RiskBreachEvent(Basemodel):
    eventId:str
    symbol:str
    currentPrice: float
    previousClose: float
    percentChange: float
    estimateVarImpact: float
    breachReason: str


