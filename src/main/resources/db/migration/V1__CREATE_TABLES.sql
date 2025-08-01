CREATE TABLE wine_reviews (
      id INT PRIMARY KEY AUTO_INCREMENT,
      csv_id VARCHAR(100),
      country VARCHAR(255),
      description TEXT,
      designation VARCHAR(255),
      points INT,
      price DECIMAL(10,2),
      province VARCHAR(100),
      region_1 VARCHAR(100),
      region_2 VARCHAR(100),
      taster_name VARCHAR(100),
      taster_twitter_handle VARCHAR(100),
      title VARCHAR(500),
      variety VARCHAR(100),
      winery VARCHAR(255)
);


CREATE TABLE wine_sentiments (
     id INT PRIMARY KEY AUTO_INCREMENT,
     wine_review_id INT NOT NULL,
     sentiment_label VARCHAR(50),         -- ex: 'positive', 'neutral', 'negative'
     sentiment_score DECIMAL(5,4),        -- ex: 0.8732 (probabilidade/confiança)
     classification_label VARCHAR(100),   -- ex: 'fruity', 'earthy', etc (se aplicar)
     classification_score DECIMAL(5,4),   -- score da classificação opcional
     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

     FOREIGN KEY (wine_review_id) REFERENCES wine_reviews(id)
);