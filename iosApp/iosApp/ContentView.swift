import SwiftUI
import Shared

struct ContentView: View {
    @KmpViewModel private var dogsViewModel: DogViewModel
    @State var state: DogViewModel.State? = nil
    
    var body: some View {
        Group {
            switch onEnum(of: state) {
                case .success(let breeds):
                    List(breeds.data, id: \.self) { breed in
                        Text(breed)
                    }
                case .loading:
                    Text("Loading...")
                case .error:
                    Text("Failed to fetch dog list")
                    Button("Fetch") {
                        dogsViewModel.fetchBreeds()
                    }
                case .none:
                    EmptyView()
            }
        }
        .onAppear { dogsViewModel.fetchBreeds() }
        .task {
            for await state in dogsViewModel.state {
                self.state = state
            }
        }
    }
}

@propertyWrapper
struct KmpViewModel<T: ViewModel>: DynamicProperty {
    @Environment(\.viewModelStoreOwner) private var owner: IosViewModelStoreOwner
    @StateObject private var wrapper: ViewModelContainer<T> = ViewModelContainer()

    var wrappedValue: T {
        if wrapper.instance == nil {
            wrapper.instance = self.owner.viewModel()
        }
        
        return wrapper.instance!
    }
}
private class ViewModelContainer<T: ViewModel>: ObservableObject {
    var instance: T? = nil
}

class IosViewModelStoreOwner: ObservableObject, ViewModelStoreOwner {

    let viewModelStore = ViewModelStore()
    
    func viewModel<T: ViewModel>(
        key: String? = nil,
        extras: CreationExtras? = nil
    ) -> T {
        do {
            return try viewModelStore.resolveViewModel(
                modelClass: T.self,
                key: key,
                extras: extras
            ) as! T
        } catch {
            fatalError("Failed to create ViewModel of type \(T.self)")
        }
    }

    /// This is called when this class is used as a `@StateObject`
    deinit {
        viewModelStore.clear()
    }
}

struct ViewModelStoreOwnerValueKey : EnvironmentKey {
    static var defaultValue = IosViewModelStoreOwner()
}

extension EnvironmentValues {
    var viewModelStoreOwner: IosViewModelStoreOwner {
        get { self[ViewModelStoreOwnerValueKey.self] }
        set { self[ViewModelStoreOwnerValueKey.self] = newValue }
    }
}

struct ViewModelStoreOwnerModifier: ViewModifier {
    let owner: IosViewModelStoreOwner = IosViewModelStoreOwner()

    func body(content: Content) -> some View {
        content.environment(\.viewModelStoreOwner, owner)
    }
}

extension View {
    func newViewModelScope() -> some View {
        self.modifier(ViewModelStoreOwnerModifier())
    }
}
