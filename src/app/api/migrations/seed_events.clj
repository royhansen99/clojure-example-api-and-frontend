(ns app.api.migrations.seed-events
  (:require [app.api.db :as db]
            [java-time.api :as jt]))

(defn event-create [name price]
  (->
    (db/execute-one!
      ["INSERT INTO events (name, price, created_at) VALUES (?, ?, ?) RETURNING id"
       name price (jt/format (jt/instant))])
    (get :id)))

(defn option-create [id name]
  (->
    (db/execute-one!
      ["INSERT INTO event_options (event_id, name) VALUES (?, ?) RETURNING id"
       id name]) 
    (get :id)))

(defn migrate-up [_]
  (let [id (event-create "Test conference" 5000)]
    (option-create id "Workshop")
    (option-create id "Storytime")))

(defn migrate-down [_]
  (db/execute! ["DELETE FROM events"])
  (db/execute! ["DELETE FROM event_options"]))
