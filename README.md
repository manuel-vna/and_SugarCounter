## SugarCounter

v1.5.6_62

This is a test app within a real-scenario environment by having the app available in the Google Play
Store.
The idea is simple: Tracking one’s sugar consumption locally on a device in a list-like manner.
The accuracy of sugar tracking is deliberately left to the user of the app.

Initially the test app was created to try out Jetpack Compose in a broader way.
Over time it evolved to a test app in general.

**Technology Stack**

* Jetpack Compose
* Room database with migration scenarios
* Navigation
* Worker
* Dependency Injection with Koin
* CI/CD with Gitlab pipelines

**Architecture**

Besides pattern implementations of e.g. workers the app uses two main architecture models:

![MVVVM and MVI architecture](documentation/architectureModel.png)

**Data Separation**

The app consists of three main data components: 
- Data objects that represent a sugar entry for a food product at a time with specific sugar values
- Data objects that represent food products that are used within sugar entries 
- Data objects returned by a remote data source, which is the Open Food Facts API.
These three data components are deliberately kept separated while sharing data with each other.
This keeps the data management flexible.


**Privacy Policy**

The privacy policy page of this app is stored here:
https://sites.google.com/view/sugarcounter-privacypolicy
It is located on the 'Google Sites' platform of the account 'jumparoundcreations@gmail.com'.

