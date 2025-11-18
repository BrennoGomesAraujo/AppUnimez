package br.unimes.appunimes

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.unimes.appunimes.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Botão de Login
        binding.btnLogin.setOnClickListener {
            fazerLogin()
        }

        // Botão de Cadastro
        binding.btnCadastro.setOnClickListener {
            cadastrarUsuarioDireto()
        }
    }

    private fun fazerLogin() {
        val email = binding.edtEmail.text.toString()
        val senha = binding.edtSenha.text.toString()

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login realizado!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, CadastroActivity::class.java))
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("password is invalid") == true -> "Senha inválida"
                        task.exception?.message?.contains("no user record") == true -> "Usuário não encontrado"
                        task.exception?.message?.contains("badly formatted") == true -> "Email inválido"
                        else -> "Erro no login"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
                binding.btnLogin.isEnabled = true
            }
    }

    private fun cadastrarUsuarioDireto() {
        val email = binding.edtEmail.text.toString()
        val senha = binding.edtSenha.text.toString()

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha email e senha", Toast.LENGTH_SHORT).show()
            return
        }

        if (senha.length < 6) {
            Toast.makeText(this, "Senha deve ter 6+ caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnCadastro.isEnabled = false

        auth.createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val nome = email.substringBefore("@").replace(".", " ")

                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(nome)
                        .build()

                    user?.updateProfile(profileUpdates)
                        ?.addOnCompleteListener {
                            Toast.makeText(
                                this,
                                "Cadastro realizado! Faça login.",
                                Toast.LENGTH_LONG
                            ).show()
                            binding.edtEmail.text?.clear()
                            binding.edtSenha.text?.clear()
                            binding.btnCadastro.isEnabled = true
                        }
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("already in use") == true -> "Email já em uso"
                        task.exception?.message?.contains("badly formatted") == true -> "Email inválido"
                        else -> "Erro no cadastro"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    binding.btnCadastro.isEnabled = true
                }
            }
    }
}