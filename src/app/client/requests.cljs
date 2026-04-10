(ns app.client.requests
  (:require [ajax.core :refer [GET POST]]
            [app.common.specs :as specs]))

(defn get-events
  {:malli/schema [:=> [:cat fn? fn?] :any]}
  [handler error-handler]
  (GET "http://localhost:3000/events"
       {:handler handler :error-handler error-handler}))

(defn get-event
  {:malli/schema [:=> [:cat fn? fn? :string] :any]}
  [handler error-handler id]
  (GET (str "http://localhost:3000/event/" id)
       {:handler handler :error-handler error-handler}))

(defn post-submission
  {:malli/schema [:=> [:cat fn? fn? :int specs/OptionsSchema specs/NewUserSchema] :any]}
  [handler error-handler event-id options
   {:keys [firstname lastname email phone]}]
  (POST (str "http://localhost:3000/event/" event-id "/submission")
        {:params {:options options :firstname firstname :lastname lastname
                  :email email :phone phone}
         :handler handler
         :error-handler error-handler}))
