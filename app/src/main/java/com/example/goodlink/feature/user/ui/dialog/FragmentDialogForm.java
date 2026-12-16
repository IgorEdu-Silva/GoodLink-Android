package com.example.goodlink.feature.user.ui.dialog;

import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.example.goodlink.R;
import android.annotation.SuppressLint;
import android.widget.EditText;
import android.widget.Toast;
import com.example.goodlink.core.domain.model.forum.RepositoryItem;
import com.example.goodlink.infrastructure.firebase.firestore.FireStoreDataManager;
import com.example.goodlink.infrastructure.firebase.forum.dto.RepositoryDocument;
import com.example.goodlink.infrastructure.locale.PortugueseResources;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FragmentDialogForm extends DialogFragment {
    public static final String RESULT_REPOSITORY_CREATED = "repository_created";
    private ImageButton btnBackForm;

    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialog);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnBackForm = view.findViewById(R.id.btnBackForm);
        Button btnSend = view.findViewById(R.id.btnSend_Form);
        int colorBtn = ContextCompat.getColor(requireContext(), R.color.light_blue);
        int textColorBtn = ContextCompat.getColor(requireContext(), isDarkMode() ? R.color.white : R.color.black);
        btnSend.setTextColor(textColorBtn);
        btnSend.setBackgroundTintList(ColorStateList.valueOf(colorBtn));

        Spinner spinner = view.findViewById(R.id.categories);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.categories,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        setSpinnerTextColor(spinner);

        int textColor = ContextCompat.getColor(requireContext(), R.color.black);

        if (view instanceof TextView) {
            ((TextView) spinner.getSelectedView()).setTextColor(textColor);
        }

        spinner.post(() -> {
           View selectedView = spinner.getSelectedView();
           if (selectedView instanceof TextView) {
                ((TextView) spinner.getSelectedView()).setTextColor(getResources().getColor(R.color.black));
           }
        });

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                setSpinnerTextColor(spinner);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent){

            }
        });

        view.post(() -> updateSpinnerOnThemeChange(spinner));

        btnBackForm.setOnClickListener(v -> dismiss());
        btnSend.setOnClickListener(v -> sendRepository(view, spinner));
    }

    private void sendRepository(View view, Spinner spinner) {
        String titulo = ((EditText) view.findViewById(R.id.titleOfLink)).getText().toString().trim();
        String descricao = ((EditText) view.findViewById(R.id.descriptionContent)).getText().toString().trim();
        String iframe = ((EditText) view.findViewById(R.id.urlFromContent)).getText().toString().trim();
        String nomeCanal = ((EditText) view.findViewById(R.id.nameOfCreator)).getText().toString().trim();
        String urlCanal = ((EditText) view.findViewById(R.id.urlFromCreator)).getText().toString().trim();
        int categoriaPos = spinner.getSelectedItemPosition();
        String categoria = categoriaPos >= 0
                ? PortugueseResources.get(requireContext()).getStringArray(R.array.categories)[categoriaPos]
                : "";

        if (titulo.isEmpty() || descricao.isEmpty() || nomeCanal.isEmpty() || iframe.isEmpty() || urlCanal.isEmpty() || categoria.isEmpty()) {
            Toast.makeText(getActivity(), R.string.preencha_todos_os_campos_ponto, Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getActivity(), R.string.faca_login_para_enviar, Toast.LENGTH_SHORT).show();
            return;
        }

        @SuppressLint("SimpleDateFormat") String dataPub = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        FireStoreDataManager fireStoreDataManager = new FireStoreDataManager();
        String userId = currentUser.getUid();
        RepositoryItem repositoryItem = new RepositoryItem(fireStoreDataManager.generateRepositoryId(), titulo, descricao,
                nomeCanal, iframe, urlCanal, categoria, userId, dataPub, false);

        fireStoreDataManager.createRepository(userId, RepositoryDocument.from(repositoryItem), new FireStoreDataManager.OnRepositoryCreatedListener() {
            @Override
            public void onRepositoryCreated(String repositoryId) {
                if (!isAdded()) return;
                Toast.makeText(getActivity(), R.string.repositorio_criado_com_sucesso, Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().setFragmentResult(RESULT_REPOSITORY_CREATED, new Bundle());
                dismiss();
            }

            @Override
            public void onRepositoryCreationFailed(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(getActivity(), getString(R.string.erro_ao_criar_repositorio, errorMessage), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSpinnerOnThemeChange(Spinner spinner) {
        spinner.post(() -> {
            int position = spinner.getSelectedItemPosition();

            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    requireContext(),
                    R.array.categories,
                    android.R.layout.simple_spinner_item
            );

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            spinner.setSelection(position, true);

            setSpinnerTextColor(spinner);
        });
    }


    private void setSpinnerTextColor(Spinner spinner) {
        int color = getResources().getColor(getSpinnerTextColor());
        View selectedView = spinner.getSelectedView();
        if (selectedView instanceof TextView) {
            ((TextView) selectedView).setTextColor(color);
        }
    }

    private int getSpinnerTextColor() {
        if (isDarkMode()) {
            return R.color.white;
        } else {
            return R.color.black;
        }
    }

    private boolean isDarkMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UiModeManager uiModeManager = (UiModeManager) requireContext().getSystemService(Context.UI_MODE_SERVICE);
            int currentMode = uiModeManager.getNightMode();
            return currentMode == UiModeManager.MODE_NIGHT_YES;
        } else {
            return false;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_page_form, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();

        Dialog dialog = getDialog();
        if (dialog != null) {
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Spinner spinner = getView().findViewById(R.id.categories);
        setSpinnerTextColor(spinner);
    }

}
