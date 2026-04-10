(ns app.client.state)

(defonce app
  (atom {:route nil
         :path-params nil
         :counter 9
         :requests {}
         :pages {}}))

(defn set-counter-increment [app]
  (swap! app update :counter inc))

(defn set-page-key [app page key value]
  (swap! app assoc-in [:pages page key] value))

(defn toggle-page-option [app page key option-id]
  (swap! app update-in [:pages page key]
         (fn [options]
           (if (some #{option-id} options)
             (remove #{option-id} options)
             (conj options option-id)))))

(defn select-page [app page]
  (get-in app [:pages page]))
