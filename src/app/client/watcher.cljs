(ns app.client.watcher)

(defn watch [_ app-atom prev next route-init render-fn]
  (let [route (get-in next [:route :name])
        prev-route (get-in prev [:route :name])
        is-changing
          (if route-init
            route-init
            (not= route prev-route))
        route-effects (get-in next [:route :effects])]
    (when is-changing
      (swap! app-atom
             update-in [:requests]
             update-vals #(assoc % :active nil)))
    (when route-effects
      (route-effects app-atom prev next is-changing)))
    (when (not= prev next)
      (render-fn next)))
