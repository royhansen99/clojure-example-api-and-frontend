(ns app.api.db.events
  (:require [app.api.db :as db]
            [java-time.api :as jt]
            [app.common.specs :as specs]))

(defn select-events []
  (db/execute!  ["SELECT * FROM events"]))

(defn select-event
  {:malli/schema [:=> [:cat :int] :any]}
  [id]
  (db/execute-one!
    ["SELECT * FROM events WHERE id = ?", id]))

(defn select-options
  {:malli/schema [:=> [:cat :int] :any]}
  [event-id]
  (db/execute!
    ["SELECT * FROM event_options WHERE event_id = ?", event-id]))

(defn select-event-with-options
  {:malli/schema [:=> [:cat :int] :any]}
  [id]
  (some-> (select-event id)
      (assoc :options (select-options id))))

(defn insert-event
  {:malli/schema [:=> [:cat :string :int] :any]}
  [name price]
  (->
    (db/execute-one!
      ["INSERT INTO events (name, price, created_at) VALUES (?, ?, ?) RETURNING id"
       name price (jt/format (jt/instant))])
    (get :id)))

(defn insert-option
  {:malli/schema [:=> [:cat :int :string] :any]}
  [event-id name]
  (->
    (db/execute-one!
      ["INSERT INTO event_options (event_id, name) VALUES (?, ?) RETURNING id"
       event-id name])
    (get :id)))

(defn insert-event-with-options
  {:malli/schema [:=> [:cat :string :int [:map [:name :string]]] :any]}
  [name price options]
  (let [id (insert-event name price)]
    (doseq [option options]
      (insert-option id (:name option)))
    id))

(defn insert-user
  {:malli/schema [:=> [:cat specs/NewUserSchema] :any]}
  [{:keys [firstname lastname email phone]}]
  (->
    (db/execute-one!
      ["INSERT INTO users (first_name, last_name, email, phone, created_at) VALUES (?, ?, ?, ?, ?) RETURNING id"
       firstname, lastname email phone
       (jt/format (jt/instant))])
    (get :id)))

(defn insert-submission
  {:malli/schema [:=> [:cat :int :int] :any]}
  [event-id user-id]
  (->
    (db/execute-one!
      ["INSERT INTO submissions (user_id, event_id, created_at) VALUES (?, ?, ?) RETURNING id"
       user-id event-id 
       (jt/format (jt/instant))])
    (get :id)))

(defn insert-submission-option
  {:malli/schema [:=> [:cat :int :int] :any]}
  [submission-id option-id]
  (->
    (db/execute-one!
      ["INSERT INTO submission_options (submission_id, option_id) VALUES (?, ?) RETURNING id"
       submission-id option-id])
    (get :id)))

(defn insert-submission-with-user-and-options
  {:malli/schema [:=> [:cat :int specs/OptionsSchema specs/NewUserSchema] :any]}
  [event-id options user]
  (let [user-id (insert-user user)
        submission-id (insert-submission event-id user-id)]
    (doseq [option-id options]
      (insert-submission-option submission-id option-id))
    submission-id))
