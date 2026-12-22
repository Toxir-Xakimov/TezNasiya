package uz.teznasiya.merchant.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.merchant.dto.CreateMerchantRequest;
import uz.teznasiya.merchant.dto.MerchantResponse;
import uz.teznasiya.merchant.model.Merchant;
import uz.teznasiya.merchant.repository.MerchantRepository;
import uz.teznasiya.user.model.User;
import uz.teznasiya.user.model.UserRole;
import uz.teznasiya.user.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class MerchantService {

    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;

    public MerchantService(UserRepository userRepository, MerchantRepository merchantRepository) {
        this.userRepository = userRepository;
        this.merchantRepository = merchantRepository;
    }


    @Transactional
    public MerchantResponse createMerchant(CreateMerchantRequest request) {
        User user =
                userRepository.findById(request.ownerId())
                        .orElseThrow(() -> new NoSuchElementException("Owner user not found: " + request.ownerId()));

        if (!user.getRole().equals(UserRole.MERCHANT)) {
            throw new IllegalStateException("Owner must have MERCHANT role");
        }

        if (merchantRepository.findByInn(request.inn()).isPresent()) {
            throw new IllegalStateException("Inn is already registered");
        }

        Merchant merchant = new Merchant();
        merchant.setOwner(user);
        merchant.setShopName(request.shopName());
        merchant.setInn(request.inn());

        merchant.setCommissionPercent(new BigDecimal("3.00"));

        return MerchantResponse.from(merchantRepository.save(merchant));
    }


    @Transactional(readOnly = true)
    public MerchantResponse getMerchantById(UUID id) {
        Merchant merchant = merchantRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Merchant not found: " + id));

        return MerchantResponse.from(merchant);
    }


    @Transactional(readOnly = true)
    public List<MerchantResponse> listMerchant(){
        return merchantRepository.findAll().stream()
                .map(MerchantResponse::from)
                .toList();
    }

}
