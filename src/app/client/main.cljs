(ns app.client.main
  {:dev/always true}
  (:require [replicant.dom :as d]
            [reitit.frontend :as rf]
            [reitit.frontend.easy :as rfe]
            [reitit.coercion.spec :as rss]
            [malli.dev.cljs :as md]
            [app.client.routes :as routes]
            [app.client.state :as state]
            [app.client.actions :as actions]
            [app.client.watcher :as watcher]))

(d/set-dispatch! (fn [event-data actions]
                   (actions/register event-data actions
                                     state/app)))

(defn render! [app]
  (let [el (js/document.getElementById "app")
        view (get-in app [:route :view])
        params (get-in app [:route :params])]
    (d/render el (if view (@view (params app)) nil))))

(defn init! []
  (md/start!)
  (rfe/start!
    (rf/router routes/table {:data {:coercion rss/coercion}})
    (fn [match history]
      (swap! state/app assoc
             :route (:data match)
             :history history
             :path-params (:path-params match)))
    {:use-fragment false})
  (render! @state/app)
  (watcher/watch nil state/app
                 @state/app @state/app true render!)
  (add-watch state/app :app-state
             (fn [& args]
               (apply watcher/watch (concat args [false render!]))))
  (js/console.log "App initialized"))

(defn ^:dev/after-load reload! []
  (md/start!)
  (render! @state/app)
  (js/console.log "App reloaded"))
