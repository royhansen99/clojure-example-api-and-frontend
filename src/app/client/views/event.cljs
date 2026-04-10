(ns app.client.views.event)

(defn render [{:keys [event error is-loading page success]}]
  [:div
   [:h1 (if is-loading 
          "Loading.."
          (:name event))]
   [:hr]
   (cond
     success "Submission registered!"
     :else
     [:div
     [:div [:b "Create a new submission!"]]
     [:br]
     [:form
      [:b (str "Price: " (:price event))]
      [:br]
      [:br]
      [:b "Choose options"]
      [:br]
      (map (fn [{:keys [name id]}]
             [:div
              [:input {:type :checkbox
                       :checked (some #{id} (:options page)) 
                       :id id
                       :on {:click [[:action/toggle-page-option
                                     (str :event (:id event))
                                     :options
                                     id]]}}]
              [:label {:for id} name]
              [:br]])
           (:options event))
      [:br]
      (map (fn [{:keys [name key]}]
             [:div
              [:b name]
              [:br]
              [:input {:type :text
                       :value (key page)
                       :on {:input [[:action/set-page-key
                                     (str :event (:id event))
                                     key 
                                     :event/target.value]]}}]]
             )
           [{:name "Firstname" :key :firstname}
            {:name "Lastname" :key :lastname}
            {:name "Email" :key :email}
            {:name "Phone" :key :phone}])]
     [:br]
     [:button {:on {:click
                    [[:action/submission-register
                      (:id event) page]]}}
      "Register"]])])
