(ns app.client.actions
  (:require [clojure.walk :as walk]
            [reitit.frontend.easy :as rfe]
            [app.client.services :as services]
            [app.client.state :as state]))

(defn interpolate [event actions]
  (walk/postwalk
   (fn [x]
     (case x
       :event/target.value (.. event -target -value)
       ;; Add more cases as needed
       x))
   actions))

(defn execute [{:keys [replicant/dom-event]} actions app]
  (doseq [[action & args] actions]
    (case action
      :action/prevent-default
      (.preventDefault dom-event)

      :action/log
      (js/console.log (apply str args))
      
      :action/increment
      (state/set-counter-increment app)
      
      :action/set-page-key
      (let [[page key value] args]
      (state/set-page-key app page key value))

      :action/toggle-page-option
      (let [[page key option-id] args]
      (state/toggle-page-option app page key option-id))
      
      :action/submission-register
      (let [[id {:keys [options firstname lastname
                        email phone]}] args]
        (services/post-submission
          app id options
          {:firstname firstname
           :lastname lastname
           :email email
           :phone phone})))))

(defn register [event-data actions app]
   (let [actions-process
        (interpolate
          (:replicant/dom-event event-data)
          actions)]
        (execute event-data actions-process
                 app)))
