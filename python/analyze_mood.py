import sys
from textblob import TextBlob

text = " ".join(sys.argv[1:])
analysis = TextBlob(text)

if analysis.sentiment.polarity > 0:
    print("happy")
elif analysis.sentiment.polarity < 0:
    print("sad")
else:
    print("neutral")
