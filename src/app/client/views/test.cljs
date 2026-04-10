(ns app.client.views.test)

(defn render [{:keys [counter]}]
  [:div
   [:h1 "Test"]
   [:hr]
   [:br][:br]
   [:div
    (str "Counter: " counter)
    " "
    [:button
     {:on {:click [[:action/increment]]}} "Increase!"]]
   [:br][:br]
   [:input
    {:placeholder "Type something.."
     :on {:input [[:action/log "Input: "
                   :event/target.value]]}}]])
