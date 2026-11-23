package cat.bielmatias.compracompartida.ui

import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.bielmatias.compracompartida.data.FirebaseContainer
import cat.bielmatias.compracompartida.data.model.Category
import cat.bielmatias.compracompartida.data.model.Product
import cat.bielmatias.compracompartida.data.model.ShoppingList
import cat.bielmatias.compracompartida.data.model.UserProfile
import cat.bielmatias.compracompartida.domain.Validation
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

enum class EditorKind { List, Category, Product }
data class EditorState(
    val kind: EditorKind,
    val id: String? = null,
    val listId: String? = null,
    val name: String = "",
    val categoryId: String? = null,
    val error: String? = null
)
data class DeleteRequest(val kind: EditorKind, val id: String, val name: String, val listId: String)

data class MemberAction(val uid: String, val name: String, val leaving: Boolean)

data class TagEditorState(
    val productId: String,
    val productName: String,
    val tags: List<String>,
    val input: String = "",
    val busy: Boolean = false,
    val error: String? = null
)

data class AppUiState(
    val sessionLoading: Boolean = true,
    val uid: String? = null,
    val displayName: String = "",
    val email: String = "",
    val authBusy: Boolean = false,
    val profileReady: Boolean = false,
    val profileBusy: Boolean = false,
    val showProfile: Boolean = false,
    val lists: List<ShoppingList> = emptyList(),
    val listsLoading: Boolean = false,
    val listsError: Boolean = false,
    val listsCached: Boolean = false,
    val listsPending: Boolean = false,
    val selected: ShoppingList? = null,
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val categoriesLoaded: Boolean = false,
    val productsLoaded: Boolean = false,
    val detailError: Boolean = false,
    val categoriesCached: Boolean = false,
    val productsCached: Boolean = false,
    val categoriesPending: Boolean = false,
    val productsPending: Boolean = false,
    val pendingWrites: Int = 0,
    val message: String? = null,
    val editor: EditorState? = null,
    val deletion: DeleteRequest? = null,
    val sharingOpen: Boolean = false,
    val sharingUid: String = "",
    val sharingRecipient: UserProfile? = null,
    val sharingLookupBusy: Boolean = false,
    val sharingBusy: Boolean = false,
    val sharingError: String? = null,
    val sharingNotice: String? = null,
    val memberProfiles: List<UserProfile> = emptyList(),
    val membersLoading: Boolean = false,
    val membersError: String? = null,
    val memberAction: MemberAction? = null,
    val tagEditor: TagEditorState? = null
)

class AppViewModel(private val container: FirebaseContainer) : ViewModel() {
    private val mutableState = MutableStateFlow(AppUiState())
    val state = mutableState.asStateFlow()
    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var membersJob: Job? = null
    private var profileJob: Job? = null
    private var sessionEpoch = 0
    private var firstSession = true

    init {
        viewModelScope.launch {
            container.authRepository.session().collect { user ->
                if (!firstSession && user?.uid == mutableState.value.uid) return@collect
                firstSession = false
                sessionEpoch++
                listJob?.cancel()
                detailJob?.cancel()
                membersJob?.cancel()
                profileJob?.cancel()
                mutableState.value = AppUiState(sessionLoading = false, uid = user?.uid,
                    displayName = user?.displayName.orEmpty(), email = user?.email.orEmpty(),
                    authBusy = mutableState.value.authBusy)
                if (user != null) {
                    observeLists(user.uid)
                    if (!mutableState.value.authBusy) repairProfile()
                }
            }
        }
    }

    fun loginWithGoogle(idToken: String) = authenticate {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        container.auth.signInWithCredential(credential).await()
    }

    fun login(email: String, password: String) = authenticate {
        container.authRepository.login(email, password)
    }

    fun register(name: String, email: String, password: String, confirmation: String) = authenticate {
        container.authRepository.register(name, email, password, confirmation)
        mutableState.update { it.copy(displayName = name.trim(), profileReady = true) }
    }

    fun resetPassword(email: String) = authenticate {
        container.authRepository.resetPassword(email)
        mutableState.update { it.copy(message = "Si el correu té un compte, rebràs les instruccions per recuperar-lo.") }
    }

    private fun authenticate(action: suspend () -> Unit) {
        if (mutableState.value.authBusy) return
        mutableState.update { it.copy(authBusy = true, message = null) }
        viewModelScope.launch {
            try { action() }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutableState.update { it.copy(message = userMessage(error)) } }
            finally {
                mutableState.update { it.copy(authBusy = false) }
                if (container.auth.currentUser != null) repairProfile()
            }
        }
    }

    fun repairProfile() {
        val user = container.auth.currentUser ?: return
        val epoch = sessionEpoch
        profileJob?.cancel()
        mutableState.update { it.copy(profileBusy = true) }
        profileJob = viewModelScope.launch {
            try {
                val profile = container.authRepository.ensureProfile(user)
                if (epoch == sessionEpoch) mutableState.update {
                    it.copy(displayName = profile.displayName, profileReady = true, profileBusy = false)
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch) mutableState.update {
                    it.copy(profileBusy = false, message = "El perfil encara no s'ha sincronitzat. Pots reintentar-ho des del perfil.")
                }
            }
        }
    }

    private fun observeLists(uid: String) {
        listJob?.cancel()
        mutableState.update { it.copy(listsLoading = true, listsError = false) }
        listJob = viewModelScope.launch {
            container.listRepository.observeLists(uid).catch { error ->
                if (error is CancellationException) throw error
                mutableState.update { it.copy(listsLoading = false, listsError = true, message = userMessage(error)) }
            }.collect { snapshot ->
                mutableState.update { it.copy(lists = snapshot.value.sortedBy { list -> list.name.lowercase() },
                    listsLoading = false, listsError = false, listsCached = snapshot.fromCache,
                    listsPending = snapshot.pendingWrites) }
            }
        }
    }

    fun retryLists() { mutableState.value.uid?.let(::observeLists) }

    fun openList(list: ShoppingList) {
        val uid = mutableState.value.uid ?: return
        if (uid !in list.memberIds) return
        detailJob?.cancel()
        membersJob?.cancel()
        mutableState.update { it.copy(selected = list, showProfile = false, categories = emptyList(),
            products = emptyList(), categoriesLoaded = false, productsLoaded = false, detailError = false,
            categoriesCached = false, productsCached = false, categoriesPending = false, productsPending = false,
            editor = null, deletion = null, message = null,
            sharingOpen = false, sharingRecipient = null, sharingUid = "", sharingError = null,
            sharingNotice = null, memberProfiles = emptyList(), membersLoading = false,
            membersError = null, memberAction = null, tagEditor = null) }
        loadMembers(list)
        detailJob = viewModelScope.launch {
            supervisorScope {
                launch {
                    container.listRepository.observeList(list.id).catch { detailFailure(it) }.collect { snapshot ->
                        val updated = snapshot.value
                        if (updated == null && !snapshot.fromCache || updated != null && uid !in updated.memberIds) {
                            closeList()
                            mutableState.update { it.copy(message = "Aquesta llista ja no està disponible per al teu compte.") }
                        } else if (updated != null) {
                            val previous = mutableState.value.selected
                            mutableState.update { it.copy(selected = updated) }
                            if (previous?.memberIds != updated.memberIds) loadMembers(updated)
                        }
                    }
                }
                launch {
                    container.categoryRepository.observeCategories(list.id).catch { detailFailure(it) }.collect { snapshot ->
                        mutableState.update { it.copy(categories = snapshot.value.sortedBy { c -> c.name.lowercase() },
                            categoriesLoaded = true, categoriesCached = snapshot.fromCache,
                            categoriesPending = snapshot.pendingWrites) }
                    }
                }
                launch {
                    container.productRepository.observeProducts(list.id).catch { detailFailure(it) }.collect { snapshot ->
                        mutableState.update { it.copy(products = snapshot.value, productsLoaded = true,
                            productsCached = snapshot.fromCache, productsPending = snapshot.pendingWrites) }
                    }
                }
            }
        }
    }

    private fun detailFailure(error: Throwable) {
        if (error is CancellationException) throw error
        if (error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            closeList()
            mutableState.update { it.copy(message = "Ja no tens accés a aquesta llista.") }
        } else mutableState.update { it.copy(detailError = true, message = userMessage(error)) }
    }

    fun retryDetail() { mutableState.value.selected?.let(::openList) }

    fun closeList() {
        membersJob?.cancel()
        detailJob?.cancel()
        mutableState.update { it.copy(selected = null, categories = emptyList(), products = emptyList(),
            editor = null, deletion = null, showProfile = false, detailError = false,
            categoriesPending = false, productsPending = false, sharingOpen = false,
            sharingRecipient = null, memberProfiles = emptyList(), membersLoading = false,
            memberAction = null, tagEditor = null, sharingBusy = false) }
    }

    private fun loadMembers(list: ShoppingList) {
        membersJob?.cancel()
        val epoch = sessionEpoch
        mutableState.update { current ->
            current.copy(
                membersLoading = true,
                membersError = null,
                memberProfiles = list.memberIds.map { uid ->
                    current.memberProfiles.find { it.uid == uid } ?: UserProfile(uid, uid)
                }
            )
        }
        membersJob = viewModelScope.launch {
            try {
                val profiles = container.sharingRepository.members(list)
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id) {
                    mutableState.update { it.copy(memberProfiles = profiles, membersLoading = false) }
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id) {
                    mutableState.update { it.copy(membersLoading = false,
                        membersError = "No s'han pogut carregar els noms. Revisa la connexió.") }
                }
            }
        }
    }

    fun showSharing(show: Boolean) {
        mutableState.update { it.copy(sharingOpen = show, sharingUid = "", sharingRecipient = null,
            sharingLookupBusy = false, sharingError = null, sharingNotice = null, memberAction = null) }
    }

    fun sharingUid(value: String) {
        mutableState.update { it.copy(sharingUid = value, sharingRecipient = null, sharingError = null,
            sharingNotice = null) }
    }

    fun lookupRecipient() {
        val current = mutableState.value
        val list = current.selected ?: return
        if (current.sharingLookupBusy || current.sharingBusy || list.ownerId != current.uid) return
        val uid = try {
            Validation.uid(current.sharingUid).also { candidate ->
                require(candidate != list.ownerId) { "No et pots afegir a tu mateix." }
                require(candidate !in list.memberIds) { "Aquest usuari ja és membre de la llista." }
                require(list.memberIds.size < 10) { "La llista ja està plena." }
            }
        } catch (error: IllegalArgumentException) {
            mutableState.update { it.copy(sharingError = userMessage(error)) }
            return
        }
        val epoch = sessionEpoch
        mutableState.update { it.copy(sharingLookupBusy = true, sharingError = null) }
        viewModelScope.launch {
            try {
                val recipient = container.sharingRepository.findUser(uid)
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id &&
                    mutableState.value.sharingUid.trim() == uid) {
                    mutableState.update { it.copy(sharingRecipient = recipient) }
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id) {
                    mutableState.update { it.copy(sharingError = userMessage(error)) }
                }
            } finally {
                if (epoch == sessionEpoch) mutableState.update { it.copy(sharingLookupBusy = false) }
            }
        }
    }

    fun addRecipient() {
        val current = mutableState.value
        val list = current.selected ?: return
        val uid = current.uid ?: return
        val recipient = current.sharingRecipient ?: return
        if (current.sharingBusy || current.sharingLookupBusy || list.ownerId != uid ||
            current.sharingUid.trim() != recipient.uid) return
        val epoch = sessionEpoch
        mutableState.update { it.copy(sharingBusy = true, sharingError = null, sharingNotice = null,
            pendingWrites = it.pendingWrites + 1) }
        viewModelScope.launch {
            try {
                container.sharingRepository.addMember(list.id, uid, recipient.uid)
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id) {
                    mutableState.update { it.copy(sharingUid = "", sharingRecipient = null,
                        sharingNotice = "${recipient.displayName} ja té accés a la llista.") }
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch) mutableState.update { it.copy(sharingError = userMessage(error)) }
            } finally {
                if (epoch == sessionEpoch) mutableState.update { it.copy(sharingBusy = false,
                    pendingWrites = (it.pendingWrites - 1).coerceAtLeast(0)) }
            }
        }
    }

    fun requestRemoveMember(profile: UserProfile) {
        val current = mutableState.value
        val list = current.selected ?: return
        if (current.uid != list.ownerId || profile.uid == list.ownerId) return
        mutableState.update { it.copy(memberAction = MemberAction(profile.uid, profile.displayName, false),
            sharingError = null) }
    }

    fun requestLeave() {
        val current = mutableState.value
        val list = current.selected ?: return
        val uid = current.uid ?: return
        if (list.ownerId == uid) return
        mutableState.update { it.copy(memberAction = MemberAction(uid, current.displayName, true),
            sharingError = null) }
    }

    fun dismissMemberAction() {
        if (!mutableState.value.sharingBusy) mutableState.update { it.copy(memberAction = null) }
    }

    fun confirmMemberAction() {
        val current = mutableState.value
        val action = current.memberAction ?: return
        val list = current.selected ?: return
        val uid = current.uid ?: return
        if (current.sharingBusy) return
        val epoch = sessionEpoch
        mutableState.update { it.copy(sharingBusy = true, sharingError = null,
            pendingWrites = it.pendingWrites + 1) }
        viewModelScope.launch {
            try {
                container.sharingRepository.removeMember(list.id, uid, action.uid)
                if (epoch == sessionEpoch && mutableState.value.selected?.id == list.id) {
                    if (action.leaving) {
                        closeList()
                        mutableState.update { it.copy(message = "Has sortit de la llista.") }
                    } else {
                        mutableState.update { it.copy(memberAction = null,
                            sharingNotice = "${action.name} ja no té accés a la llista.") }
                    }
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch) mutableState.update { it.copy(sharingError = userMessage(error),
                    memberAction = null) }
            } finally {
                if (epoch == sessionEpoch) mutableState.update { it.copy(sharingBusy = false,
                    pendingWrites = (it.pendingWrites - 1).coerceAtLeast(0)) }
            }
        }
    }

    fun editTags(product: Product?) {
        mutableState.update { it.copy(tagEditor = product?.let { p ->
            TagEditorState(p.id, p.name, p.tags) }) }
    }

    fun tagInput(value: String) {
        mutableState.update { it.copy(tagEditor = it.tagEditor?.copy(input = value, error = null)) }
    }

    fun addTag() {
        val editor = mutableState.value.tagEditor ?: return
        if (editor.busy) return
        try {
            val tags = Validation.tags(editor.tags + editor.input)
            mutableState.update { it.copy(tagEditor = editor.copy(tags = tags, input = "", error = null)) }
        } catch (error: IllegalArgumentException) {
            mutableState.update { it.copy(tagEditor = editor.copy(error = userMessage(error))) }
        }
    }

    fun removeTag(tag: String) {
        mutableState.update { it.copy(tagEditor = it.tagEditor?.let { editor ->
            if (editor.busy) editor else editor.copy(tags = editor.tags.filterNot { it == tag }, error = null)
        }) }
    }

    fun saveTags() {
        val editor = mutableState.value.tagEditor ?: return
        val listId = mutableState.value.selected?.id ?: return
        if (editor.busy) return
        val tags = try {
            Validation.tags(if (editor.input.isBlank()) editor.tags else editor.tags + editor.input)
        } catch (error: IllegalArgumentException) {
            mutableState.update { it.copy(tagEditor = editor.copy(error = userMessage(error))) }
            return
        }
        val epoch = sessionEpoch
        mutableState.update { it.copy(tagEditor = editor.copy(tags = tags, input = "", busy = true, error = null),
            pendingWrites = it.pendingWrites + 1) }
        viewModelScope.launch {
            try {
                container.productRepository.updateTags(listId, editor.productId, tags).await()
                if (epoch == sessionEpoch && mutableState.value.selected?.id == listId) {
                    mutableState.update { it.copy(tagEditor = null) }
                }
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (epoch == sessionEpoch) mutableState.update { state ->
                    state.copy(tagEditor = state.tagEditor?.copy(busy = false, error = userMessage(error)))
                }
            } finally {
                if (epoch == sessionEpoch) mutableState.update { it.copy(pendingWrites =
                    (it.pendingWrites - 1).coerceAtLeast(0)) }
            }
        }
    }

    fun showProfile(show: Boolean) { mutableState.update { it.copy(showProfile = show, message = null) } }
    fun dismissMessage() { mutableState.update { it.copy(message = null) } }
    fun edit(editor: EditorState?) { mutableState.update { it.copy(editor = editor) } }
    fun editorName(name: String) { mutableState.update { it.copy(editor = it.editor?.copy(name = name, error = null)) } }
    fun editorCategory(categoryId: String?) { mutableState.update { it.copy(editor = it.editor?.copy(categoryId = categoryId)) } }
    fun requestDelete(request: DeleteRequest?) { mutableState.update { it.copy(deletion = request) } }

    fun saveEditor() {
        val editor = mutableState.value.editor ?: return
        val uid = mutableState.value.uid ?: return
        try {
            val maximum = when (editor.kind) { EditorKind.List -> 60; EditorKind.Category -> 40; EditorKind.Product -> 100 }
            val name = Validation.name(editor.name, maximum, "un nom")
            val task = when (editor.kind) {
                EditorKind.List -> if (editor.id == null) container.listRepository.create(uid, name)
                    else container.listRepository.rename(editor.id, name)
                EditorKind.Category -> if (editor.id == null) container.categoryRepository.create(requireNotNull(editor.listId), name)
                    else container.categoryRepository.rename(requireNotNull(editor.listId), editor.id, name)
                EditorKind.Product -> {
                    // Conservo la categoria encara que no s’hagi carregat.
                    val categoryId = editor.categoryId
                    if (editor.id == null) container.productRepository.create(requireNotNull(editor.listId), uid, name, categoryId)
                    else container.productRepository.edit(requireNotNull(editor.listId), editor.id, name, categoryId)
                }
            }
            mutableState.update { it.copy(editor = null) }
            trackWrite(task, editor)
        } catch (error: Exception) {
            mutableState.update { it.copy(editor = editor.copy(error = userMessage(error))) }
        }
    }

    fun confirmDelete() {
        val request = mutableState.value.deletion ?: return
        if (request.listId != mutableState.value.selected?.id) return
        val task = when (request.kind) {
            EditorKind.Category -> container.categoryRepository.delete(request.listId, request.id)
            EditorKind.Product -> container.productRepository.delete(request.listId, request.id)
            EditorKind.List -> return
        }
        mutableState.update { it.copy(deletion = null) }
        trackWrite(task)
    }

    fun setCompleted(product: Product, completed: Boolean) {
        val listId = mutableState.value.selected?.id ?: return
        trackWrite(container.productRepository.setCompleted(listId, product.id, completed))
    }

    private fun trackWrite(task: Task<Void>, draft: EditorState? = null) {
        val epoch = sessionEpoch
        mutableState.update { it.copy(pendingWrites = it.pendingWrites + 1) }
        // Distingeixo el canvi local de la confirmació del servidor.
        task.addOnCompleteListener { result ->
            if (epoch != sessionEpoch) return@addOnCompleteListener
            mutableState.update { current ->
                val error = result.exception
                val canRestore = draft != null && current.editor == null &&
                    (draft.kind == EditorKind.List || draft.listId == current.selected?.id)
                current.copy(pendingWrites = (current.pendingWrites - 1).coerceAtLeast(0),
                    message = if (error != null) userMessage(error) else current.message,
                    editor = if (error != null && canRestore) draft?.copy(error = userMessage(error)) else current.editor)
            }
        }
    }

    fun logout() {
        val current = mutableState.value
        if (current.pendingWrites > 0 || current.listsPending || current.categoriesPending || current.productsPending) {
            mutableState.update { it.copy(message = "Hi ha canvis pendents. Recupera la connexió abans de sortir.") }
            return
        }
        sessionEpoch++
        listJob?.cancel()
        detailJob?.cancel()
        membersJob?.cancel()
        profileJob?.cancel()
        container.authRepository.logout()
        mutableState.value = AppUiState(sessionLoading = false)
    }
}
