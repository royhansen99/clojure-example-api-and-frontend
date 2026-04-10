(ns app.api.routes
  (:require [ring.util.response
              :refer [resource-response response not-found
                      bad-request]]
            [app.api.db.events :as events]))

(defn get-test [_]
  (response {:status "test"}))

(defn get-events [_]
  (response (events/select-events)))

(def get-event
  {:parameters {:path [:map
                       [:id [:int {:min 1}]]]}
   :handler 
     (fn [{{{:keys [id]} :path} :parameters}]
       (if-let [event (events/select-event-with-options id)]
         (response event)
         (not-found nil)))})

(def post-create-event
  {:parameters
    {:body [:map
            [:name [:string {:min 1}]]
            [:price [:int]]
            [:options
             [:vector
              [:map
               [:name [:string {:min 1}]]]]]]}
   :handler
     (fn [{{:keys [name price options]} :body-params}]
       (->
         (events/insert-event-with-options
           name price options)
         (events/select-event-with-options)
         (response)))}) 

(def post-submission
  {:parameters
   {:path [:map [:id [:int {:min 1}]]]
    :body [:map
           [:firstname [:string {:min 1}]]
           [:lastname [:string {:min 1}]]
           [:email [:string {:min 1}]]
           [:phone [:string {:min 1}]]
           [:options [:sequential [:int {:min 1}]]]
           ]}
   :handler (fn [params]
                 (let [user (select-keys (:body-params params)
                                         [:firstname :lastname :email
                                          :phone])
                       options (get-in params [:body-params :options])
                       id (get-in params [:parameters :path :id])
                       event (events/select-event-with-options id)]
                   (cond (not event)
                           (bad-request (str "Event not found: " id))

                         (not (every?
                           (set (map (fn[{:keys [id]}] id) (:options event)))
                           options))
                         (bad-request "One or more options not found.")

                         (not (apply distinct? options))
                         (bad-request "One or more duplicate options.")

                         :else
                         (-> (events/insert-submission-with-user-and-options
                               id options user)
                             (response)))))})

(def table
  [[["/events" {:get get-events}]
    ["/event/:id" {:get get-event}]
    ["/event/:id/submission" {:post post-submission}]
    ["/event" {:post post-create-event}]]
   ["/test" {:get get-test}]])
