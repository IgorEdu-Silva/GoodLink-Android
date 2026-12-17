package com.example.goodlink.feature.forum.ui.adapter;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodlink.feature.user.ui.dialog.FragmentDialogForm;
import com.example.goodlink.core.domain.model.forum.RepositoryItem;
import com.example.goodlink.infrastructure.firebase.database.FireBaseDataBase;
import com.example.goodlink.infrastructure.firebase.firestore.FireStoreDataManager;
import com.example.goodlink.feature.forum.presentation.FilterViewModel;
import com.example.goodlink.R;
import com.example.goodlink.infrastructure.locale.PortugueseResources;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FragmentPageRepository extends Fragment {
    private RecyclerView recyclerView;
    private AdapterRepository adapter;
    private List<RepositoryItem> Repository;
    private List<RepositoryItem> repositoryFull;
    private DatabaseReference repositoryRef;
    private FireStoreDataManager firestoreDataManager;
    private Map<String, String> userIdToNameMap;
    private FilterViewModel filterViewModel;
    private SearchView searchView;
    private EditText searchEditText;
    private Button buttonMenuOptionsMain;
    private Map<Integer, Runnable> menuActionMap;
    private ChipGroup filterChips;
    private Chip sortChip;
    private int selectedSortId = View.NO_ID;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);

        menuActionMap = new HashMap<>();
        menuActionMap.put(R.id.orderByDate, this::sortRepositoriesByDate);
        menuActionMap.put(R.id.orderByAlphabetically, this::sortRepositoryAlphabetically);
        menuActionMap.put(R.id.orderByLikes, this::sortRepositoriesByLikes);
        menuActionMap.put(R.id.orderByComments, this::sortRepositoriesByComments);
        menuActionMap.put(R.id.filterByCategory, () -> {
            View anchorView = getActivity().findViewById(R.id.ButtonMenuOptionsMain);
            if (anchorView != null) {
                showCategoryMenu(anchorView);
            }
        });
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FireBaseDataBase firebaseDatabase = new FireBaseDataBase();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
//        firebaseDatabase.testConnection();

        View view = inflater.inflate(R.layout.fragment_page_repository, container, false);
        recyclerView = view.findViewById(R.id.viewRepository);
        Repository = new ArrayList<>();
        firestoreDataManager = new FireStoreDataManager();
        searchView = view.findViewById(R.id.searchRepository);
        buttonMenuOptionsMain = view.findViewById(R.id.ButtonMenuOptionsMain);
        filterChips = view.findViewById(R.id.filterChips);

        repositoryRef = FirebaseDatabase.getInstance().getReference("repositories");
        adapter = new AdapterRepository(Repository, repositoryRef, getContext(), userIdToNameMap, firestoreDataManager);
        setupRecyclerView();

        firestoreDataManager.getRepositoryFromFirestore(new FireStoreDataManager.OnRepositoryLoadedListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onRepositoriesLoaded(List<RepositoryItem> repositories) {
                if (userIdToNameMap != null) {
                    Repository.addAll(repositories);
                    adapter.notifyDataSetChanged();
                    repositoryFull = new ArrayList<>(Repository);
                    Toast.makeText(getContext(), R.string.repositorios_carregados, Toast.LENGTH_SHORT).show();
                    refreshCommentCounts();
                    setupFilterChips();
                } else {
                    firestoreDataManager.getUserIdToNameMap(new FireStoreDataManager.OnUserIdToNameMapListener() {

                        @Override
                        public void onUserIdToNameMapLoaded(Map<String, String> map) {

                            userIdToNameMap = map;
                            setupRecyclerView();

                            firestoreDataManager.getRepositoryFromFirestore(new FireStoreDataManager.OnRepositoryLoadedListener() {

                                @Override
                                public void onRepositoriesLoaded(List<RepositoryItem> repositories) {

                                    Repository.clear();
                                    Repository.addAll(repositories);

                                    repositoryFull = new ArrayList<>(repositories);

                                    adapter.notifyDataSetChanged();
                                    refreshCommentCounts();
                                    setupFilterChips();
                                }

                                @Override
                                public void onRepositoriesLoadFailed(String errorMessage) {
                                    Log.e("FragmentPageRepository", errorMessage);
                                }
                            });
                        }

                        @Override
                        public void onUserIdToNameMapLoadFailed(String errorMessage) {
                            Log.e("FragmentPageRepository", errorMessage);
                        }
                    });
                }
            }

            @Override
            public void onRepositoriesLoadFailed(String errorMessage) {
                Log.e("FragmentPageRepository", "Erro ao carregar repositórios do Firestore: " + errorMessage);
            }
        });

        filterViewModel = new ViewModelProvider(requireActivity()).get(FilterViewModel.class);

        requireActivity().getSupportFragmentManager().setFragmentResultListener(
                FragmentDialogForm.RESULT_REPOSITORY_CREATED, getViewLifecycleOwner(),
                (requestKey, result) -> reloadRepositories());

        searchView.setFocusable(true);
        searchView.setFocusableInTouchMode(true);
        searchView.setIconifiedByDefault(false);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterViewModel.setFilterText(newText);
                return true;
            }
        });

        filterViewModel.getFilterText().observe(getViewLifecycleOwner(), new Observer<String>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onChanged(String newFilterText) {
                if (newFilterText.isEmpty()) {
                    Repository.clear();
                    if (repositoryFull != null) {
                        Repository.addAll(repositoryFull);
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Repository.clear();
                    Repository.addAll(filterRepositories(repositoryFull, newFilterText));
                    adapter.notifyDataSetChanged();
                }
            }
        });

        buttonMenuOptionsMain.setOnClickListener(v -> {
            if (!v.isEnabled()) return;

            PopupMenu popupMenu = new PopupMenu(requireContext(), v);
            MenuInflater inflaterMenu = popupMenu.getMenuInflater();
            inflaterMenu.inflate(R.menu.menu_options_main, popupMenu.getMenu());

            popupMenu.setOnMenuItemClickListener(item -> {
                Runnable action = menuActionMap.get(item.getItemId());
                if (action != null) {
                    action.run();
                    return true;
                }
                return false;
            });

            popupMenu.show();
        });

        if (currentUser != null && currentUser.isAnonymous()) {
            buttonMenuOptionsMain.setEnabled(false);
            buttonMenuOptionsMain.setAlpha(0.5f);
        }

        return view;
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, MenuInflater inflater) {
        Log.e(TAG, "onCreateOptionsMenu: Menu criado");
        inflater.inflate(R.menu.menu_options_main, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Log.d(TAG, "onOptionsItemSelected: " + item.getTitle());
        Runnable action = menuActionMap.get(item.getItemId());
        if (action != null) {
            action.run();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSortMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(requireContext(), view);
        popupMenu.getMenu().add(Menu.NONE, 0, Menu.NONE, R.string.ordenar_por_ordem_alfab_tica);
        popupMenu.getMenu().add(Menu.NONE, 1, Menu.NONE, R.string.ordenar_por_data);

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == 0) {
                sortRepositoryAlphabetically();
                return true;
            } else if (itemId == 1) {
                sortRepositoriesByDate();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void sortRepositoryAlphabetically() {
        Repository.sort(
                Comparator.comparing(
                        RepositoryItem::title,
                        Comparator.nullsLast(String::compareToIgnoreCase)
                )
        );
        adapter.notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void sortRepositoriesByDate() {
        Repository.sort(
                Comparator.comparing(
                        this::parseDate,
                        Comparator.nullsLast(LocalDate::compareTo)
                )
        );
        adapter.notifyDataSetChanged();
    }

    // Mais curtidos primeiro; empate fica na ordem em que já estava.
    @SuppressLint("NotifyDataSetChanged")
    private void sortRepositoriesByLikes() {
        Repository.sort((a, b) -> Long.compare(b.likesCount(), a.likesCount()));
        adapter.notifyDataSetChanged();
    }

    // Opção A: [Ordenar ▾] + [Todas] + um chip por categoria. Escolher uma categoria filtra na hora;
    // "Todas" volta à lista completa. Quem entrou sem conta vê os chips desabilitados (como o ☰).
    private void setupFilterChips() {
        if (filterChips == null || repositoryFull == null || !isAdded()) return;
        filterChips.removeAllViews();
        selectedSortId = View.NO_ID; // a lista recarregada volta à ordem original
        filterChips.setSingleSelection(true);
        filterChips.setSelectionRequired(true);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean enabled = user != null && !user.isAnonymous();

        sortChip = new Chip(requireContext());
        sortChip.setText(R.string.ordenar);
        sortChip.setChipIconResource(R.drawable.ic_sort_rounded);
        sortChip.setChipIconVisible(true);
        sortChip.setCloseIconResource(R.drawable.ic_arrow_drop_down_rounded);
        sortChip.setCloseIconVisible(true);
        sortChip.setCheckable(false);
        sortChip.setEnabled(enabled);
        sortChip.setOnClickListener(this::showSortChipMenu);
        sortChip.setOnCloseIconClickListener(this::showSortChipMenu);
        filterChips.addView(sortChip);

        Chip all = newFilterChip(getString(R.string.todas_categorias), enabled);
        all.setOnClickListener(v -> showAllRepositories());
        filterChips.addView(all);
        all.setChecked(true);

        List<String> categories = getCategoryList();
        List<String> storedValues = java.util.Arrays.asList(
                PortugueseResources.get(requireContext()).getStringArray(R.array.categories));
        String[] displayNames = getResources().getStringArray(R.array.categories);
        for (String category : categories) {
            int index = storedValues.indexOf(category);
            Chip chip = newFilterChip(index >= 0 ? displayNames[index] : category, enabled);
            chip.setOnClickListener(v -> filterRepositoriesByCategory(category));
            filterChips.addView(chip);
        }
    }

    private Chip newFilterChip(String text, boolean enabled) {
        Chip chip = new Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle);
        chip.setText(text);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(true);
        chip.setEnabled(enabled);
        return chip;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void showAllRepositories() {
        Repository.clear();
        Repository.addAll(repositoryFull);
        adapter.notifyDataSetChanged();
    }

    // Opção B: as opções de ordenação abrem num painel inferior (M3), com ✓ na opção ativa.
    private void showSortChipMenu(View anchor) {
        BottomSheetDialog sheet = new BottomSheetDialog(requireContext());
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_sort, null);
        bindSortOption(sheet, content, R.id.sortOptionDate, R.id.orderByDate,
                R.drawable.ic_calendar_rounded, R.string.data_de_publica_o);
        bindSortOption(sheet, content, R.id.sortOptionAlphabetical, R.id.orderByAlphabetically,
                R.drawable.ic_sort_by_alpha_rounded, R.string.alfab_tica);
        bindSortOption(sheet, content, R.id.sortOptionLikes, R.id.orderByLikes,
                R.drawable.ic_thumb_up_rounded_outline, R.string.mais_curtidos);
        bindSortOption(sheet, content, R.id.sortOptionComments, R.id.orderByComments,
                R.drawable.ic_comment_outline, R.string.mais_comentados);
        sheet.setContentView(content);
        sheet.show();
    }

    private void bindSortOption(BottomSheetDialog sheet, View content, int rowId, int actionId,
                                int iconRes, int textRes) {
        View row = content.findViewById(rowId);
        boolean selected = actionId == selectedSortId;
        android.widget.ImageView icon = row.findViewById(R.id.sortOptionIcon);
        android.widget.TextView text = row.findViewById(R.id.sortOptionText);
        icon.setImageResource(iconRes);
        text.setText(textRes);
        row.findViewById(R.id.sortOptionCheck).setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        if (selected) {
            int primary = com.google.android.material.color.MaterialColors.getColor(row,
                    androidx.appcompat.R.attr.colorPrimary);
            icon.setColorFilter(primary);
            text.setTextColor(primary);
        }
        row.setSelected(selected);
        row.setOnClickListener(v -> {
            Runnable action = menuActionMap.get(actionId);
            if (action != null) action.run();
            selectedSortId = actionId;
            sortChip.setText(textRes);
            sheet.dismiss();
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void sortRepositoriesByComments() {
        Repository.sort((a, b) -> Long.compare(b.commentsCount(), a.commentsCount()));
        adapter.notifyDataSetChanged();
    }

    // Recontagem ao voltar para o feed (ex.: depois de comentar).
    @Override
    public void onResume() {
        super.onResume();
        if (repositoryFull != null) refreshCommentCounts();
    }

    // Busca o total de comentários de cada publicação e atualiza os cards.
    private void refreshCommentCounts() {
        if (firestoreDataManager == null) return;
        firestoreDataManager.getCommentCountsByRepository(counts -> {
            if (!isAdded() || adapter == null) return;
            List<RepositoryItem> all = repositoryFull != null ? repositoryFull : Repository;
            for (RepositoryItem item : all) {
                Long count = counts.get(item.id());
                item.applyCommentsCount(count == null ? 0L : count);
            }
            adapter.notifyItemRangeChanged(0, Repository.size());
        });
    }

    private LocalDate parseDate(RepositoryItem item) {
        if (item.publishedAt() == null) return null;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return LocalDate.parse(item.publishedAt(), formatter);
    }

    private void showCategoryMenu(View anchorView) {
        PopupMenu popupMenu = new PopupMenu(requireContext(), anchorView);
        Menu menu = popupMenu.getMenu();

        // As categorias ficam gravadas em português; o menu mostra o nome no idioma do app
        // e filtra pelo valor gravado.
        List<String> categories = getCategoryList();
        List<String> storedValues = java.util.Arrays.asList(
                PortugueseResources.get(requireContext()).getStringArray(R.array.categories));
        String[] displayNames = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.size(); i++) {
            String category = categories.get(i);
            int index = storedValues.indexOf(category);
            menu.add(Menu.NONE, i, Menu.NONE, index >= 0 ? displayNames[index] : category);
        }

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                String category = categories.get(item.getItemId());
                filterRepositoriesByCategory(category);
                return true;
            }
        });

        popupMenu.show();
    }

    public void reloadRepositories() {
        firestoreDataManager.getRepositoryFromFirestore(new FireStoreDataManager.OnRepositoryLoadedListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onRepositoriesLoaded(List<RepositoryItem> repositories) {
                repositoryFull = new ArrayList<>(repositories);
                Repository.clear();
                Repository.addAll(repositories);
                adapter.notifyDataSetChanged();
                Toast.makeText(getContext(), R.string.repositorios_recarregados, Toast.LENGTH_SHORT).show();
                refreshCommentCounts();
                setupFilterChips();
            }

            @Override
            public void onRepositoriesLoadFailed(String errorMessage) {
                Log.e("FragmentPageRepository", "Erro ao carregar repositórios do Firestore: " + errorMessage);
                Toast.makeText(getContext(), R.string.erro_ao_recarregar_repositorios, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<String> getCategoryList() {
        List<String> categories = new ArrayList<>();
        for (RepositoryItem repository : repositoryFull) {
            String category = repository.category();
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }
        return categories;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void filterRepositoriesByCategory(String category) {
        List<RepositoryItem> filteredRepositories = new ArrayList<>();
        for (RepositoryItem repository : repositoryFull) {
            if (repository.category().equalsIgnoreCase(category)) {
                filteredRepositories.add(repository);
            }
        }

        Repository.clear();
        Repository.addAll(filteredRepositories);
        adapter.notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setupRecyclerView() {
        if (userIdToNameMap != null) {
            adapter = new AdapterRepository(Repository, repositoryRef, getContext(), userIdToNameMap, firestoreDataManager);
        } else {
            adapter = new AdapterRepository(Repository, repositoryRef, getContext(), new HashMap<>(), firestoreDataManager);

            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            recyclerView.setAdapter(adapter);
        }
        adapter.setOnItemClickListener(this::openWebPage);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter.notifyDataSetChanged();
    }

    private List<RepositoryItem> filterRepositories(List<RepositoryItem> allRepositories, String filterText) {
        if (allRepositories == null) {
            return Collections.emptyList();
        }
        List<RepositoryItem> filteredRepositories = new ArrayList<>();
        for (RepositoryItem repository : allRepositories) {
            String titulo = repository.title();
            String categoria = repository.category();
            String nomeCanal = repository.channelName();

            if (titulo != null && categoria != null && nomeCanal != null) {
                String filter = filterText.toLowerCase();
                if (titulo.toLowerCase().contains(filter) ||
                        categoria.toLowerCase().contains(filter) ||
                        nomeCanal.toLowerCase().contains(filter)) {
                    filteredRepositories.add(repository);
                }
            }
        }
        return filteredRepositories;
    }

    private void openWebPage(String url) {
        Uri webpage = Uri.parse(url);
        Intent intent = new Intent(Intent.ACTION_VIEW, webpage);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Log.d(TAG, "Não é possível abrir a URL: " + url);
        }
    }
}