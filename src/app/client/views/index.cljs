(ns app.client.views.index
  (:require [reitit.frontend.easy :as rfe]))

(defn render [{:keys [events error is-loading]}]
  [:div
   [:h1 (if is-loading "Loading.." "Events")]
   [:hr]
   [:div
    (map (fn [{:keys [id name price]}]
           [:a {:style {:display "block"}
                :href (rfe/href :route/event {:id id})}
            name])
         events)]])
