(ns app.client.routes
  (:require [app.client.views.index :as view-index]
            [app.client.views.test :as view-test]
            [app.client.views.event :as view-event]
            [app.client.services :as services]
            [app.client.state :as state]))

(def route-index 
  {:name :route/index
   :view #'view-index/render
   :params (fn [app]
             (let [get-events (services/get-events-selector app)
                   {:keys [data error is-loading]} get-events]
               {:events data :error error :is-loading is-loading}))
   :effects
     (fn [atom prev next route-init]
       (when route-init
         (services/get-events atom)))})

(def route-test 
  {:name :route/test
   :view #'view-test/render
   :params (fn [app]
             {:counter (:counter app)})})

(def route-event 
  {:name :route/event
   :view #'view-event/render
   :params (fn [app]
             (let [id (get-in app [:path-params :id])
                   get-event (services/get-event-selector app id)
                   {post-error :error
                    post-loading :is-loading
                    post-data :data}
                     (services/post-submission-selector app id)
                   {:keys [data error is-loading]} get-event]
               {:event data :error error
                :is-loading is-loading
                :page (state/select-page
                        app (str :event id))
                :success (if (and post-data 
                                  (not post-loading)
                                  (not post-error))
                           true
                           false)}))
   :effects
     (fn [atom prev next route-init]
       (let [id (get-in next [:path-params :id])]
         (when route-init
           ((services/get-event atom id)
            ))))})

(def table 
  [["/" route-index]
   ["/test" route-test]
   ["/event/:id" route-event]])
