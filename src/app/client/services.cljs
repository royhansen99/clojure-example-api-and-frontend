(ns app.client.services
  (:require [app.client.requests :as requests]))

(defonce services-interval 5000)

(defn handler-update-atom [app-atom req id & args]
  (apply req
         (fn [result]
           (swap! app-atom
                  (fn [current]
                    (let [request (get-in current [:requests id])]
                      (if (= (:data request) result)
                        current
                        (->> (assoc request
                                    :data result :loading-complete true)
                             (assoc-in current [:requests id])))))))

         (concat [(fn [error-result]
                    (swap! app-atom
                           (fn [current]
                             (if (get-in current [:requests id :data])
                               current
                               (-> (assoc-in current [:requests id :error] error-result)
                                   (assoc-in [:requests id :loading-complete] true))))))]
                 args)))

(defn interval-wrapper [app-atom req id interval & args]
  (let
    [prev @app-atom

     identifier (-> (.random js/Math)
                    (.toString 36)
                    (.substring 2 12))

     next
       (swap! app-atom
              (fn [current]
                (if (get-in current
                            [:requests id :active])
                  current
                  (assoc-in current [:requests id :active] identifier))))

     update-success (not= prev next)

     interval-fn
       (fn interval-fn [is-interval]
         (when (= identifier (get-in @app-atom [:requests id :active]))
           (when
             (or
               is-interval
               (not (get-in @app-atom [:requests id :data])))
             (apply handler-update-atom app-atom req id args))

           (when interval
             (js/setTimeout (fn [] (interval-fn true)) interval))))]

    (when update-success
      (interval-fn false)))) 

(defn is-loading [request]
  (assoc request :is-loading
         (not (:loading-complete request))))

(defn get-events [app-atom]
  (interval-wrapper app-atom requests/get-events :get-events services-interval))

(defn get-events-selector [app]
  (-> (get-in app [:requests :get-events])
      (is-loading)))

(defn get-event [app-atom id]
  (interval-wrapper app-atom requests/get-event (str :get-event id) services-interval id))

(defn get-event-selector [app id]
  (-> (get-in app [:requests (str :get-event id)])
      (is-loading)))

(defn post-submission [app-atom id options user]
  (handler-update-atom app-atom requests/post-submission
                       (str :post-submission id)
                       id options user))

(defn post-submission-selector [app id]
  (-> (get-in app [:requests (str :post-submission id)])
      (is-loading)))
