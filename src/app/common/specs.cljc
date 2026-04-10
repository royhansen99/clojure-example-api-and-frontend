(ns app.common.specs)

(def NewUserSchema
  [:map
   [:phone :string]
   [:email :string]
   [:firstname :string]
   [:lastname :string]])

(def OptionsSchema
  [:sequential [:and int? [:> 0]]])
